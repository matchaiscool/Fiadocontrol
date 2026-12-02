import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { FieldHelpComponent } from '../../shared/field-help/field-help.component';

interface Tienda {
  idTienda: number;
  nombreComercial: string;
  giroNegocio: string;
  rucComerciante: string;
  dniComerciante: string;
  direccion: string;
  telefono: string;
  estadoActivo: boolean;
  idUsuarioAdmin: number;
  adminNombreCompleto: string;
  adminEmail: string;
}

@Component({
  selector: 'app-tiendas',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FieldHelpComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Gestión de Comercios</h1>
        <p>Alta y baja de comercios afiliados en la plataforma multi-tienda (US01).</p>
      </div>
      <button type="button" class="btn btn-primary" (click)="toggleForm()">
        {{ showForm() ? 'Cerrar formulario' : '+ Nuevo comercio' }}
      </button>
    </div>

    @if (errorMsg()) {
      <div class="alert alert-error">{{ errorMsg() }}</div>
    }
    @if (successMsg()) {
      <div class="alert alert-success">{{ successMsg() }}</div>
    }

    @if (showForm()) {
      <div class="card">
        <div class="card-title">Registrar nuevo comercio y administrador</div>
        <form [formGroup]="form" (ngSubmit)="guardar()">
          <div class="form-grid">
            <div class="form-group">
              <label>Nombre comercial<app-field-help texto="Nombre con el que los clientes conocen la tienda." /></label>
              <input type="text" formControlName="nombreComercial" placeholder="Ej. Bodega San Martín" />
            </div>
            <div class="form-group">
              <label>Giro de negocio<app-field-help texto="Actividad de la tienda, por ejemplo bodega o peluquería." /></label>
              <input type="text" formControlName="giroNegocio" placeholder="Ej. Abarrotes / Bazar / Peluquería" />
            </div>
            <div class="form-group">
              <label>RUC (11 dígitos)<app-field-help texto="RUC de 11 dígitos. No puede repetirse entre tiendas." /></label>
              <input type="text" formControlName="rucComerciante" maxlength="11" placeholder="20123456789" />
            </div>
            <div class="form-group">
              <label>DNI del comerciante (8 dígitos)<app-field-help texto="DNI de 8 dígitos del dueño de la tienda." /></label>
              <input type="text" formControlName="dniComerciante" maxlength="8" placeholder="12345678" />
            </div>
            <div class="form-group">
              <label>Dirección<app-field-help texto="Calle, número y distrito." /></label>
              <input type="text" formControlName="direccion" placeholder="Av. Principal 123" />
            </div>
            <div class="form-group">
              <label>Teléfono<app-field-help texto="Número de contacto, sin espacios ni guiones." /></label>
              <input type="text" formControlName="telefono" placeholder="987654321" />
            </div>
          </div>

          <div class="card-title" style="margin-top: 20px;">Credenciales del Administrador de Tienda</div>
          <div class="form-grid">
            <div class="form-group">
              <label>Nombres del administrador<app-field-help texto="Nombres de quien administrará la tienda." /></label>
              <input type="text" formControlName="adminNombres" placeholder="Nombres" />
            </div>
            <div class="form-group">
              <label>Apellidos del administrador<app-field-help texto="Apellidos de quien administrará la tienda." /></label>
              <input type="text" formControlName="adminApellidos" placeholder="Apellidos" />
            </div>
            <div class="form-group">
              <label>Usuario<app-field-help texto="Nombre de usuario único del administrador." /></label>
              <input type="text" formControlName="adminUsername" placeholder="admin_bodega" />
            </div>
            <div class="form-group">
              <label>Correo electrónico<app-field-help texto="Correo con el que el administrador iniciará sesión." /></label>
              <input type="email" formControlName="adminEmail" placeholder="correo@tienda.com" />
            </div>
            <div class="form-group">
              <label>Contraseña inicial<app-field-help texto="Clave inicial de acceso. Mínimo 6 caracteres." /></label>
              <input type="password" formControlName="adminPassword" placeholder="Mínimo 6 caracteres" />
            </div>
          </div>

          <div class="form-actions">
            <button type="button" class="btn btn-outline" (click)="toggleForm()">Cancelar</button>
            <button type="submit" class="btn btn-success" [disabled]="saving()">
              {{ saving() ? 'Guardando...' : 'Guardar comercio' }}
            </button>
          </div>
        </form>
      </div>
    }

    <div class="card">
      <div class="card-title">Comercios registrados</div>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>RUC</th>
              <th>Nombre comercial</th>
              <th>Giro</th>
              <th>Administrador</th>
              <th>Correo</th>
              <th>Teléfono</th>
              <th>Estado</th>
              <th class="text-right">Acciones</th>
            </tr>
          </thead>
          <tbody>
            @for (t of tiendas(); track t.idTienda) {
              <tr>
                <td>{{ t.rucComerciante }}</td>
                <td><strong>{{ t.nombreComercial }}</strong></td>
                <td>{{ t.giroNegocio }}</td>
                <td>{{ t.adminNombreCompleto }}</td>
                <td>{{ t.adminEmail }}</td>
                <td>{{ t.telefono }}</td>
                <td>
                  <span class="badge" [class.badge-success]="t.estadoActivo" [class.badge-danger]="!t.estadoActivo">
                    {{ t.estadoActivo ? 'Activo' : 'Inactivo' }}
                  </span>
                </td>
                <td class="text-right">
                  <button type="button" class="btn btn-sm"
                          [class.btn-danger-outline]="t.estadoActivo"
                          [class.btn-outline]="!t.estadoActivo"
                          (click)="toggleEstado(t)">
                    {{ t.estadoActivo ? 'Dar de baja' : 'Reactivar' }}
                  </button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="8" class="empty-state">No hay comercios registrados.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class TiendasComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  private readonly apiUrl = `${resolveApiBaseUrl()}/tiendas`;

  readonly tiendas = signal<Tienda[]>([]);
  readonly showForm = signal(false);
  readonly saving = signal(false);
  readonly errorMsg = signal('');
  readonly successMsg = signal('');

  readonly form = this.fb.nonNullable.group({
    nombreComercial: ['', Validators.required],
    giroNegocio: ['', Validators.required],
    rucComerciante: ['', [Validators.required, Validators.pattern(/^\d{11}$/)]],
    dniComerciante: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
    direccion: ['', Validators.required],
    telefono: ['', Validators.required],
    adminNombres: ['', Validators.required],
    adminApellidos: ['', Validators.required],
    adminUsername: ['', [Validators.required, Validators.minLength(3)]],
    adminEmail: ['', [Validators.required, Validators.email]],
    adminPassword: ['', [Validators.required, Validators.minLength(6)]]
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    this.http.get<Tienda[]>(this.apiUrl).subscribe({
      next: (data) => this.tiendas.set(data),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Error al cargar comercios.')
    });
  }

  toggleForm(): void {
    this.errorMsg.set('');
    this.successMsg.set('');
    this.showForm.update((v) => !v);
  }

  guardar(): void {
    if (this.form.invalid) {
      this.errorMsg.set('Complete correctamente todos los campos (RUC 11 dígitos, DNI 8 dígitos).');
      return;
    }
    this.saving.set(true);
    this.errorMsg.set('');
    this.http.post<Tienda>(this.apiUrl, this.form.getRawValue()).subscribe({
      next: () => {
        this.saving.set(false);
        this.successMsg.set('Comercio registrado correctamente.');
        this.form.reset();
        this.showForm.set(false);
        this.cargar();
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(err?.error?.message || 'No se pudo registrar el comercio.');
      }
    });
  }

  toggleEstado(t: Tienda): void {
    this.http.patch<Tienda>(`${this.apiUrl}/${t.idTienda}/estado`, { estadoActivo: !t.estadoActivo }).subscribe({
      next: () => this.cargar(),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Error al cambiar estado.')
    });
  }
}
