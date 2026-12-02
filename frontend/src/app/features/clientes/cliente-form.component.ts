import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { ClienteItem } from './clientes-list.component';

@Component({
  selector: 'app-cliente-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  template: `
    <div class="page-header">
      <div>
        <h1>{{ editingId() ? 'Editar cliente' : 'Registro de clientes' }}</h1>
        <p>Complete la información personal y condiciones crediticias del cliente (US04).</p>
      </div>
      <a routerLink="/clientes" class="btn btn-outline">Volver al listado</a>
    </div>

    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }
    @if (successMsg()) { <div class="alert alert-success">{{ successMsg() }}</div> }

    <div class="card">
      <div class="card-title">Datos del cliente</div>
      <form [formGroup]="form" (ngSubmit)="guardar()">
        <div class="form-grid">
          <div class="form-group">
            <label>Nombres</label>
            <input type="text" formControlName="nombres" placeholder="Ingrese los nombres" />
          </div>
          <div class="form-group">
            <label>Apellidos</label>
            <input type="text" formControlName="apellidos" placeholder="Ingrese los apellidos" />
          </div>
        </div>

        <div class="form-grid-3" style="margin-top: 14px;">
          <div class="form-group">
            <label>N° documento (DNI - 8 dígitos)</label>
            <input type="text" maxlength="8" formControlName="dni" placeholder="Ingrese el DNI" />
          </div>
          <div class="form-group">
            <label>Teléfono</label>
            <input type="text" formControlName="telefono" placeholder="Ingrese el teléfono" />
          </div>
          <div class="form-group">
            <label>Correo electrónico (acceso portal)</label>
            <input type="email" formControlName="email" placeholder="cliente@correo.com" />
          </div>
        </div>

        <div class="form-grid" style="margin-top: 14px;">
          <div class="form-group">
            <label>Dirección</label>
            <input type="text" formControlName="direccion" placeholder="Ingrese la dirección" />
          </div>
          <div class="form-group">
            <label>Estado</label>
            <select formControlName="estadoActivo">
              <option [ngValue]="true">Activo</option>
              <option [ngValue]="false">Inactivo</option>
            </select>
          </div>
        </div>

        <div class="card-title" style="margin-top: 24px;">Condiciones Crediticias y Tasas Pactadas</div>
        <div class="form-grid-3">
          <div class="form-group">
            <label>Moneda</label>
            <select formControlName="moneda">
              <option value="PEN">Soles (PEN)</option>
              <option value="USD">Dólares (USD)</option>
            </select>
          </div>
          <div class="form-group">
            <label>Límite de crédito</label>
            <input type="number" step="0.01" formControlName="limiteCredito" placeholder="1000.00" />
          </div>
          <div class="form-group">
            <label>Plazo máximo (meses)</label>
            <input type="number" min="1" formControlName="maxMeses" />
          </div>

          <div class="form-group">
            <label>Tipo de tasa compensatoria</label>
            <select formControlName="tipoTasa">
              <option value="NOMINAL">Nominal (TN)</option>
              <option value="EFECTIVA">Efectiva (TE)</option>
            </select>
          </div>
          <div class="form-group">
            <label>Período de tasa compensatoria</label>
            <select formControlName="periodoTasa">
              <option value="ANUAL">Anual</option>
              <option value="MENSUAL">Mensual</option>
            </select>
          </div>
          <div class="form-group">
            <label>Capitalización compensatoria</label>
            <select formControlName="capitalizacionDias">
              <option [ngValue]="1">Diaria (cada 1 día)</option>
              <option [ngValue]="30">Mensual (cada 30 días)</option>
            </select>
          </div>

          <div class="form-group">
            <label>Tasa compensatoria (%)</label>
            <input type="number" step="0.0001" formControlName="tasaCompensatoriaPct" placeholder="24.00" />
          </div>
          <div class="form-group">
            <label>Tipo tasa moratoria</label>
            <select formControlName="tipoTasaMora">
              <option value="NOMINAL">Nominal (TN)</option>
              <option value="EFECTIVA">Efectiva (TE)</option>
            </select>
          </div>
          <div class="form-group">
            <label>Período / Cap. mora</label>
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
            <label>Tasa moratoria (%)</label>
            <input type="number" step="0.0001" formControlName="tasaMoratoriaPct" placeholder="12.00" />
          </div>
          <div class="form-group">
            <label>Día de corte mensual (1-30)</label>
            <input type="number" min="1" max="30" formControlName="diaCorte" />
          </div>
          <div class="form-group">
            <label>Día límite de pago (1-30)</label>
            <input type="number" min="1" max="30" formControlName="diaPago" />
          </div>
        </div>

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
                <td class="text-right">{{ c.moneda === 'USD' ? '$' : 'S/' }} {{ c.limiteCredito | number:'1.2-2' }}</td>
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
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly apiUrl = `${resolveApiBaseUrl()}/clientes`;

  readonly editingId = signal<number | null>(null);
  readonly clientesRecientes = signal<ClienteItem[]>([]);
  readonly saving = signal(false);
  readonly errorMsg = signal('');
  readonly successMsg = signal('');

  readonly form = this.fb.nonNullable.group({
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

  cargarRecientes(): void {
    this.http.get<ClienteItem[]>(this.apiUrl).subscribe({
      next: (data) => this.clientesRecientes.set(data.slice(0, 5))
    });
  }

  guardar(): void {
    if (this.form.invalid) {
      this.errorMsg.set('Revise los campos obligatorios (DNI 8 dígitos, días entre 1 y 30).');
      return;
    }
    const v = this.form.getRawValue();
    const payload = {
      nombres: v.nombres,
      apellidos: v.apellidos,
      dni: v.dni,
      telefono: v.telefono,
      email: v.email || null,
      direccion: v.direccion,
      moneda: v.moneda,
      limiteCredito: v.limiteCredito,
      maxMeses: v.maxMeses,
      tipoTasa: v.tipoTasa,
      periodoTasa: v.periodoTasa,
      capitalizacionDias: v.capitalizacionDias,
      tasaCompensatoria: Number((v.tasaCompensatoriaPct / 100).toFixed(8)),
      tasaMoratoria: Number((v.tasaMoratoriaPct / 100).toFixed(8)),
      tipoTasaMora: v.tipoTasaMora,
      periodoTasaMora: v.periodoTasaMora,
      capitalizacionDiasMora: v.capitalizacionDiasMora,
      diaCorte: v.diaCorte,
      diaPago: v.diaPago,
      estadoActivo: v.estadoActivo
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
        this.cargarRecientes();
        if (id) {
          this.router.navigate(['/clientes']);
        } else {
          this.form.reset({
            moneda: 'PEN', limiteCredito: 1000, maxMeses: 12,
            tipoTasa: 'NOMINAL', periodoTasa: 'ANUAL', capitalizacionDias: 1, tasaCompensatoriaPct: 24,
            tipoTasaMora: 'NOMINAL', periodoTasaMora: 'ANUAL', capitalizacionDiasMora: 1, tasaMoratoriaPct: 12,
            diaCorte: 20, diaPago: 26, estadoActivo: true
          });
        }
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(err?.error?.message || 'Error al guardar el cliente.');
      }
    });
  }
}
