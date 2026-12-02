import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { simbolo } from '../../core/models/cobranza.model';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { ClienteItem } from './clientes-list.component';
import { FieldHelpComponent } from '../../shared/field-help/field-help.component';

@Component({
  selector: 'app-cliente-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, FieldHelpComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>{{ editingId() ? 'Editar cliente' : 'Registro de clientes' }}</h1>
        <p>Complete la información personal y condiciones crediticias del cliente (US04).</p>
      </div>
      <a routerLink="/clientes" class="btn btn-outline">Volver al listado</a>
    </div>

    <div class="card">
      <div class="card-title">Datos del cliente</div>
      <form [formGroup]="form" (ngSubmit)="guardar()">
        @if (!editingId()) {
          <div class="form-group" style="margin-bottom: 14px;">
            <label>Usuario<app-field-help texto="Elija una cuenta que ya existe o registre a la persona manualmente." /></label>
            <select formControlName="idUsuario" (change)="elegirUsuario()">
              <option [ngValue]="null">Registrar manualmente (crea un usuario nuevo)</option>
              @for (u of usuarios(); track u.idUsuario) {
                <option [ngValue]="u.idUsuario">{{ u.nombres }} {{ u.apellidos }} ({{ u.email }})</option>
              }
            </select>
          </div>
        }
        <div class="form-grid">
          <div class="form-group">
            <label>Nombres<app-field-help texto="Nombres completos, como figuran en el DNI." /></label>
            <input type="text" formControlName="nombres" placeholder="Ingrese los nombres" />
          </div>
          <div class="form-group">
            <label>Apellidos<app-field-help texto="Apellidos completos, como figuran en el DNI." /></label>
            <input type="text" formControlName="apellidos" placeholder="Ingrese los apellidos" />
          </div>
        </div>

        <div class="form-grid-3" style="margin-top: 14px;">
          <div class="form-group">
            <label>N° documento (DNI - 8 dígitos)<app-field-help texto="DNI de 8 dígitos. No puede repetirse en la misma tienda." /></label>
            <input type="text" maxlength="8" formControlName="dni" placeholder="Ingrese el DNI" />
          </div>
          <div class="form-group">
            <label>Teléfono<app-field-help texto="Número de contacto, sin espacios ni guiones." /></label>
            <input type="text" formControlName="telefono" placeholder="Ingrese el teléfono" />
          </div>
          <div class="form-group">
            <label>Correo electrónico (acceso portal)<app-field-help texto="Correo usado para iniciar sesión." /></label>
            <input type="email" formControlName="email" [readonly]="!!form.controls.idUsuario.value" placeholder="cliente@correo.com" />
          </div>
        </div>

        <div class="form-grid" style="margin-top: 14px;">
          <div class="form-group">
            <label>Dirección<app-field-help texto="Calle, número y distrito." /></label>
            <input type="text" formControlName="direccion" placeholder="Ingrese la dirección" />
          </div>
          <div class="form-group">
            <label>Estado<app-field-help texto="Indica si el registro está activo o dado de baja." /></label>
            <select formControlName="estadoActivo">
              <option [ngValue]="true">Activo</option>
              <option [ngValue]="false">Inactivo</option>
            </select>
          </div>
        </div>

        <div class="card-title" style="margin-top: 24px;">Condiciones Crediticias y Tasas Pactadas</div>
        <div class="form-grid-3">
          <div class="form-group">
            <label>Moneda<app-field-help texto="Moneda de la línea de crédito y de todos sus cálculos." /></label>
            <select formControlName="moneda">
              <option value="PEN">Soles (PEN)</option>
              <option value="USD">Dólares (USD)</option>
            </select>
          </div>
          <div class="form-group">
            <label>Límite de crédito<app-field-help texto="Máximo que el cliente puede deber. Se rechazan las compras que lo superen." /></label>
            <input type="number" step="0.01" formControlName="limiteCredito" placeholder="1000.00" />
          </div>
          <div class="form-group">
            <label>Plazo máximo (meses)<app-field-help texto="Cantidad máxima de cuotas mensuales permitida." /></label>
            <input type="number" min="1" formControlName="maxMeses" />
          </div>

          <div class="form-group">
            <label>Tipo de tasa compensatoria<app-field-help texto="Nominal: depende de la capitalización. Efectiva: ya la incluye." /></label>
            <select formControlName="tipoTasa">
              <option value="NOMINAL">Nominal (TN)</option>
              <option value="EFECTIVA">Efectiva (TE)</option>
            </select>
          </div>
          <div class="form-group">
            <label>Período de tasa compensatoria<app-field-help texto="Tiempo al que corresponde la tasa. Año de 360 días y mes de 30." /></label>
            <select formControlName="periodoTasa">
              <option value="ANUAL">Anual</option>
              <option value="MENSUAL">Mensual</option>
            </select>
          </div>
          <div class="form-group">
            <label>Capitalización compensatoria<app-field-help texto="Cada cuántos días se suma el interés al capital. Solo influye en una tasa nominal." /></label>
            <select formControlName="capitalizacionDias">
              <option [ngValue]="1">Diaria (cada 1 día)</option>
              <option [ngValue]="30">Mensual (cada 30 días)</option>
            </select>
          </div>

          <div class="form-group">
            <label>Tasa compensatoria (%)<app-field-help texto="Interés por el crédito, en porcentaje. Para 24% escriba 24." /></label>
            <input type="number" step="0.0001" formControlName="tasaCompensatoriaPct" placeholder="24.00" />
          </div>
          <div class="form-group">
            <label>Tipo tasa moratoria<app-field-help texto="Indica si la tasa por atraso es nominal o efectiva." /></label>
            <select formControlName="tipoTasaMora">
              <option value="NOMINAL">Nominal (TN)</option>
              <option value="EFECTIVA">Efectiva (TE)</option>
            </select>
          </div>
          <div class="form-group">
            <label>Período / Cap. mora<app-field-help texto="Tiempo al que corresponde la tasa por atraso." /><app-field-help texto="Cada cuántos días se suma la mora. Solo influye en una tasa nominal." /></label>
            <div style="display:flex; gap:8px;">
              <select formControlName="periodoTasaMora">
                <option value="ANUAL">Anual</option>
                <option value="MENSUAL">Mensual</option>
              </select>
              <select formControlName="capitalizacionDiasMora">
                <option [ngValue]="1">Diaria</option>
                <option [ngValue]="30">Mensual</option>
              </select>
            </div>
          </div>

          <div class="form-group">
            <label>Tasa moratoria (%)<app-field-help texto="Interés por pagar tarde, en porcentaje. Para 12% escriba 12." /></label>
            <input type="number" step="0.0001" formControlName="tasaMoratoriaPct" placeholder="12.00" />
          </div>
          <div class="form-group">
            <label>Día de corte mensual (1-30)<app-field-help texto="Último día del ciclo. Las compras posteriores pasan al mes siguiente." /></label>
            <input type="number" min="1" max="30" formControlName="diaCorte" />
          </div>
          <div class="form-group">
            <label>Día límite de pago (1-30)<app-field-help texto="Día límite para pagar sin mora. Debe ser coherente con el día de corte." /></label>
            <input type="number" min="1" max="30" formControlName="diaPago" />
          </div>
        </div>

        @if (errorMsg()) { <div class="alert alert-error" style="margin-top:14px;">{{ errorMsg() }}</div> }
        @if (successMsg()) { <div class="alert alert-success" style="margin-top:14px;">{{ successMsg() }}</div> }

        <div class="form-actions">
          <a routerLink="/clientes" class="btn btn-outline">Cancelar</a>
          <button type="submit" class="btn btn-primary" [disabled]="saving()">
            {{ saving() ? 'Guardando...' : 'Guardar cliente' }}
          </button>
        </div>
      </form>
    </div>

    <div class="card">
      <div class="card-title">Clientes registrados</div>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>DNI</th>
              <th>Nombre completo</th>
              <th>Teléfono</th>
              <th class="text-right">Límite de crédito</th>
              <th>Estado</th>
            </tr>
          </thead>
          <tbody>
            @for (c of clientesRecientes(); track c.idCliente) {
              <tr>
                <td>{{ c.dni }}</td>
                <td>{{ c.nombres }} {{ c.apellidos }}</td>
                <td>{{ c.telefono }}</td>
                <td class="text-right">{{ simbolo(c.moneda) }} {{ c.limiteCredito | number:'1.2-2' }}</td>
                <td>
                  <span class="badge" [class.badge-success]="c.estadoActivo" [class.badge-danger]="!c.estadoActivo">
                    {{ c.estadoActivo ? 'Activo' : 'Inactivo' }}
                  </span>
                </td>
              </tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class ClienteFormComponent implements OnInit {
  readonly simbolo = simbolo;
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly apiUrl = `${resolveApiBaseUrl()}/clientes`;

  readonly editingId = signal<number | null>(null);
  readonly usuarios = signal<{ idUsuario: number; nombres: string; apellidos: string; email: string }[]>([]);
  readonly clientesRecientes = signal<ClienteItem[]>([]);
  readonly saving = signal(false);
  readonly errorMsg = signal('');
  readonly successMsg = signal('');

  readonly form = this.fb.nonNullable.group({
    idUsuario: [null as number | null],
    nombres: ['', Validators.required],
    apellidos: ['', Validators.required],
    dni: ['', [Validators.required, Validators.pattern(/^\d{8}$/)]],
    telefono: ['', Validators.required],
    email: [''],
    direccion: ['', Validators.required],
    moneda: ['PEN', Validators.required],
    limiteCredito: [1000, [Validators.required, Validators.min(1)]],
    maxMeses: [12, [Validators.required, Validators.min(1)]],
    tipoTasa: ['NOMINAL', Validators.required],
    periodoTasa: ['ANUAL', Validators.required],
    capitalizacionDias: [1, Validators.required],
    tasaCompensatoriaPct: [24, [Validators.required, Validators.min(0.01)]],
    tipoTasaMora: ['NOMINAL', Validators.required],
    periodoTasaMora: ['ANUAL', Validators.required],
    capitalizacionDiasMora: [1, Validators.required],
    tasaMoratoriaPct: [12, [Validators.required, Validators.min(0)]],
    diaCorte: [20, [Validators.required, Validators.min(1), Validators.max(30)]],
    diaPago: [26, [Validators.required, Validators.min(1), Validators.max(30)]],
    estadoActivo: [true]
  });

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      const id = Number(idParam);
      this.editingId.set(id);
      this.http.get<ClienteItem>(`${this.apiUrl}/${id}`).subscribe({
        next: (c) => {
          this.form.patchValue({
            ...c,
            tasaCompensatoriaPct: Number((c.tasaCompensatoria * 100).toFixed(6)),
            tasaMoratoriaPct: Number((c.tasaMoratoria * 100).toFixed(6))
          });
        }
      });
    }
    this.cargarRecientes();
  }

  elegirUsuario(): void {
    const u = this.usuarios().find((x) => x.idUsuario === this.form.value.idUsuario);
    this.form.patchValue({ nombres: u?.nombres ?? '', apellidos: u?.apellidos ?? '', email: u?.email ?? '' });
  }

  cargarRecientes(): void {
    if (!this.editingId()) {
      this.http.get<any[]>(`${this.apiUrl}/usuarios-disponibles`).subscribe({
        next: (data) => this.usuarios.set(data)
      });
    }
    this.http.get<ClienteItem[]>(this.apiUrl).subscribe({
      next: (data) => this.clientesRecientes.set(data.slice(0, 5))
    });
  }

  guardar(): void {
    if (this.form.invalid) {
      this.errorMsg.set('Revise los campos obligatorios (DNI 8 dígitos, días entre 1 y 30).');
      return;
    }
    const { tasaCompensatoriaPct, tasaMoratoriaPct, ...datos } = this.form.getRawValue();
    const payload = {
      ...datos,
      email: datos.email || null,
      tasaCompensatoria: Number((tasaCompensatoriaPct / 100).toFixed(8)),
      tasaMoratoria: Number((tasaMoratoriaPct / 100).toFixed(8))
    };

    this.saving.set(true);
    this.errorMsg.set('');
    const id = this.editingId();
    const req$ = id
      ? this.http.put<ClienteItem>(`${this.apiUrl}/${id}`, payload)
      : this.http.post<ClienteItem>(this.apiUrl, payload);

    req$.subscribe({
      next: () => {
        this.saving.set(false);
        this.successMsg.set('Cliente guardado correctamente.');
        if (id) {
          this.router.navigate(['/clientes']);
        } else {
          this.cargarRecientes();
          this.form.reset();
        }
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(err?.error?.message || 'Error al guardar el cliente.');
      }
    });
  }
}
