import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { AuthService, resolveApiBaseUrl } from '../../core/services/auth.service';
import { Rol } from '../../core/models/auth.model';
import { FieldHelpComponent } from '../../shared/field-help/field-help.component';

interface UsuarioItem {
  idUsuario: number;
  username: string;
  email: string;
  rol: Rol;
  nombres: string | null;
  apellidos: string | null;
  telefono: string | null;
  estadoActivo: boolean;
}

@Component({
  selector: 'app-usuarios',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FieldHelpComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Registro de usuario</h1>
        <p>Administración de cuentas y perfiles de acceso.</p>
      </div>
    </div>

    @if (errorMsg()) {
      <div class="alert alert-error">{{ errorMsg() }}</div>
    }
    @if (successMsg()) {
      <div class="alert alert-success">{{ successMsg() }}</div>
    }

    <div class="card">
      <form [formGroup]="form" (ngSubmit)="guardar()">
        <div class="form-grid">
          <div class="form-group">
            <label>Nombres<app-field-help texto="Nombres completos, como figuran en el DNI." /></label>
            <input type="text" formControlName="nombres" placeholder="Ingrese los nombres" />
          </div>
          <div class="form-group">
            <label>Apellidos<app-field-help texto="Apellidos completos, como figuran en el DNI." /></label>
            <input type="text" formControlName="apellidos" placeholder="Ingrese los apellidos" />
          </div>

          <div class="form-group full-width">
            <label>Correo electrónico<app-field-help texto="Correo usado para iniciar sesión." /></label>
            <input type="email" formControlName="email" placeholder="ejemplo@correo.com" />
          </div>

          <div class="form-group">
            <label>Contraseña<app-field-help texto="Clave de acceso de la cuenta." /></label>
            <input type="password" formControlName="password" placeholder="Ingrese una contraseña" />
          </div>
          <div class="form-group">
            <label>Confirmar contraseña<app-field-help texto="Repita exactamente la misma contraseña." /></label>
            <input type="password" formControlName="confirmPassword" placeholder="Confirme la contraseña" />
          </div>

          <div class="form-group">
            <label>Rol<app-field-help texto="Define qué pantallas y acciones podrá usar la persona." /></label>
            <select formControlName="rol">
              <option value="">Seleccione un rol</option>
              @if (isSysAdmin()) {
                <option value="ADMIN_SISTEMA">Administrador de Sistema</option>
              }
              <option value="ADMIN_TIENDA">Administrador de Tienda</option>
              <option value="CLIENTE">Cliente</option>
            </select>
          </div>
          <div class="form-group">
            <label>Teléfono<app-field-help texto="Número de contacto, sin espacios ni guiones." /></label>
            <input type="text" formControlName="telefono" placeholder="Ingrese el número de teléfono" />
          </div>

          <div class="form-group full-width">
            <label>Estado<app-field-help texto="Indica si el registro está activo o dado de baja." /></label>
            <select formControlName="estadoActivo">
              <option [ngValue]="true">Activo</option>
              <option [ngValue]="false">Inactivo</option>
            </select>
          </div>
        </div>

        <div class="form-actions">
          <button type="button" class="btn btn-outline" (click)="limpiar()">Cancelar</button>
          <button type="submit" class="btn btn-success" [disabled]="saving()">
            {{ saving() ? 'Guardando...' : 'Guardar usuario' }}
          </button>
        </div>
      </form>
    </div>

    <div class="card">
      <div class="card-title">Usuarios registrados</div>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>Nombre completo</th>
              <th>Correo</th>
              <th>Rol</th>
              <th>Teléfono</th>
              <th>Estado</th>
              <th class="text-right">Acción</th>
            </tr>
          </thead>
          <tbody>
            @for (u of usuarios(); track u.idUsuario) {
              <tr>
                <td>{{ (u.nombres || '') + ' ' + (u.apellidos || '') || u.username }}</td>
                <td>{{ u.email }}</td>
                <td><span class="badge badge-info">{{ u.rol }}</span></td>
                <td>{{ u.telefono || '-' }}</td>
                <td>
                  <span class="badge" [class.badge-success]="u.estadoActivo" [class.badge-danger]="!u.estadoActivo">
                    {{ u.estadoActivo ? 'Activo' : 'Inactivo' }}
                  </span>
                </td>
                <td class="text-right">
                  <button type="button" class="btn btn-outline btn-sm" (click)="toggleEstado(u)">
                    {{ u.estadoActivo ? 'Desactivar' : 'Activar' }}
                  </button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="6" class="empty-state">No hay usuarios registrados.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class UsuariosComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);
  private readonly apiUrl = `${resolveApiBaseUrl()}/usuarios`;

  readonly usuarios = signal<UsuarioItem[]>([]);
  readonly saving = signal(false);
  readonly errorMsg = signal('');
  readonly successMsg = signal('');

  readonly form = this.fb.nonNullable.group({
    nombres: ['', Validators.required],
    apellidos: ['', Validators.required],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(6)]],
    confirmPassword: ['', Validators.required],
    rol: ['', Validators.required],
    telefono: [''],
    estadoActivo: [true]
  });

  ngOnInit(): void {
    this.cargar();
  }

  isSysAdmin(): boolean {
    return this.auth.hasRole(['ADMIN_SISTEMA']);
  }

  cargar(): void {
    this.http.get<UsuarioItem[]>(this.apiUrl).subscribe({
      next: (data) => this.usuarios.set(data),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Error al cargar usuarios.')
    });
  }

  guardar(): void {
    if (this.form.invalid) {
      this.errorMsg.set('Complete todos los campos obligatorios.');
      return;
    }
    const val = this.form.getRawValue();
    if (val.password !== val.confirmPassword) {
      this.errorMsg.set('Las contraseñas no coinciden.');
      return;
    }
    this.saving.set(true);
    this.errorMsg.set('');
    this.successMsg.set('');
    this.http.post<UsuarioItem>(this.apiUrl, {
      nombres: val.nombres,
      apellidos: val.apellidos,
      email: val.email,
      password: val.password,
      rol: val.rol,
      telefono: val.telefono,
      estadoActivo: val.estadoActivo
    }).subscribe({
      next: () => {
        this.saving.set(false);
        this.successMsg.set('Usuario guardado correctamente.');
        this.limpiar();
        this.cargar();
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(err?.error?.message || 'Error al guardar usuario.');
      }
    });
  }

  toggleEstado(u: UsuarioItem): void {
    this.http.patch<UsuarioItem>(`${this.apiUrl}/${u.idUsuario}/estado`, { estadoActivo: !u.estadoActivo }).subscribe({
      next: () => this.cargar()
    });
  }

  limpiar(): void {
    this.form.reset({
      nombres: '',
      apellidos: '',
      email: '',
      password: '',
      confirmPassword: '',
      rol: '',
      telefono: '',
      estadoActivo: true
    });
  }
}
