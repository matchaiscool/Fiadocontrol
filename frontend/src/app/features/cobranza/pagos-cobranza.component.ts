import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { EstadoCuentaItem, Evaluacion, PagoItem, hoyLocal, simbolo } from '../../core/models/cobranza.model';
import { FieldHelpComponent } from '../../shared/field-help/field-help.component';

@Component({
  selector: 'app-pagos-cobranza',
  standalone: true,
  imports: [CommonModule, FormsModule, FieldHelpComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Pagos y cobranza</h1>
        <p>Simule la mora y cobre el total en un solo pago (US09).</p>
      </div>
    </div>

    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }
    @if (successMsg()) { <div class="alert alert-success">{{ successMsg() }}</div> }

    <div class="card">
      <div class="card-title">Liquidación total</div>
      <div class="form-grid-3">
        <div class="form-group">
          <label>Estado de cuenta pendiente<app-field-help texto="Estado de cuenta que desea cobrar." /></label>
          <select [(ngModel)]="idEstado" (ngModelChange)="evaluar()">
            <option [ngValue]="0">Seleccione...</option>
            @for (e of pendientes(); track e.idEstadoCuenta) {
              <option [ngValue]="e.idEstadoCuenta">
                #{{ e.idEstadoCuenta }} {{ e.clienteNombre }} - {{ e.periodoMes }}/{{ e.periodoAnio }} ({{ e.estado }})
              </option>
            }
          </select>
        </div>
        <div class="form-group">
          <label>Fecha de evaluación<app-field-help texto="Día en que se calcula el total. Si pasa de la fecha de pago, se agrega mora." /></label>
          <input type="date" [(ngModel)]="fecha" (ngModelChange)="evaluar()" />
        </div>
        <div class="form-group">
          <label>Método de pago<app-field-help texto="Medio con el que paga el cliente. Se debe pagar el total exacto." /></label>
          <select [(ngModel)]="metodo">
            <option value="EFECTIVO">Efectivo</option>
            <option value="YAPE">Yape</option>
            <option value="PLIN">Plin</option>
            <option value="TRANSFERENCIA">Transferencia</option>
            <option value="TARJETA">Tarjeta</option>
          </select>
        </div>
      </div>

      @if (ev(); as v) {
        <p style="margin:16px 0 10px;">
          Vencimiento: {{ v.fechaPagoPactada | date:'dd/MM/yyyy' }} · Días de mora: <strong>{{ v.diasMora }}</strong> ·
          TED mora: <strong>{{ v.tedMora | number:'1.7-7' }}</strong> ·
          Saldo vencido: <strong>{{ s() }} {{ v.saldoVencido | number:'1.2-2' }}</strong>
        </p>
        <div class="kpi-grid">
          <div class="kpi-card"><div class="kpi-label">1.° Mora</div><div class="kpi-value">{{ s() }} {{ v.interesMoratorio | number:'1.2-2' }}</div></div>
          <div class="kpi-card"><div class="kpi-label">2.° Interés compensatorio</div><div class="kpi-value">{{ s() }} {{ v.interesCompensatorio | number:'1.2-2' }}</div></div>
          <div class="kpi-card"><div class="kpi-label">3.° Capital</div><div class="kpi-value">{{ s() }} {{ v.capital | number:'1.2-2' }}</div></div>
          <div class="kpi-card"><div class="kpi-label">Total único a pagar</div><div class="kpi-value">{{ s() }} {{ v.totalExigible | number:'1.2-2' }}</div></div>
        </div>
        <div class="form-actions">
          <button type="button" class="btn btn-success" [disabled]="saving()" (click)="pagar(v)">
            {{ saving() ? 'Registrando...' : 'Liquidar total' }}
          </button>
        </div>
      }
    </div>

    <div class="card">
      <div class="card-title">Pagos registrados</div>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>#</th><th>Cliente</th><th>Fecha</th><th class="text-right">Días mora</th><th class="text-right">Mora</th>
              <th class="text-right">Interés</th><th class="text-right">Capital</th><th class="text-right">Total</th><th>Método</th>
            </tr>
          </thead>
          <tbody>
            @for (p of pagos(); track p.idPago) {
              <tr>
                <td>{{ p.idPago }}</td>
                <td><strong>{{ p.clienteNombre }}</strong></td>
                <td>{{ p.fechaPago | date:'dd/MM/yyyy' }}</td>
                <td class="text-right">{{ p.diasMora }}</td>
                <td class="text-right">{{ simbolo(p.moneda) }} {{ p.montoMoraPagado | number:'1.2-2' }}</td>
                <td class="text-right">{{ simbolo(p.moneda) }} {{ p.montoInteresPagado | number:'1.2-2' }}</td>
                <td class="text-right">{{ simbolo(p.moneda) }} {{ p.montoCapitalPagado | number:'1.2-2' }}</td>
                <td class="text-right"><strong>{{ simbolo(p.moneda) }} {{ p.montoTotalPagado | number:'1.2-2' }}</strong></td>
                <td>{{ p.metodoPago }}</td>
              </tr>
            } @empty {
              <tr><td colspan="9" class="empty-state">No hay pagos registrados.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class PagosCobranzaComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly route = inject(ActivatedRoute);
  private readonly baseUrl = resolveApiBaseUrl();
  readonly simbolo = simbolo;

  readonly estados = signal<EstadoCuentaItem[]>([]);
  readonly pendientes = computed(() => this.estados().filter((e) => e.estado !== 'PAGADO'));
  readonly pagos = signal<PagoItem[]>([]);
  readonly ev = signal<Evaluacion | null>(null);
  readonly saving = signal(false);
  readonly errorMsg = signal('');
  readonly successMsg = signal('');
  idEstado = 0;
  fecha = hoyLocal();
  metodo = 'EFECTIVO';
  private consulta = 0;

  s(): string { return simbolo(this.ev()?.moneda); }

  ngOnInit(): void {
    this.idEstado = Number(this.route.snapshot.queryParamMap.get('estado') ?? 0);
    this.cargar();
    this.evaluar();
  }

  cargar(): void {
    this.http.get<EstadoCuentaItem[]>(`${this.baseUrl}/estados-cuenta`).subscribe({ next: (d) => this.estados.set(d) });
    this.http.get<PagoItem[]>(`${this.baseUrl}/pagos`).subscribe({ next: (d) => this.pagos.set(d) });
  }

  evaluar(): void {
    const n = ++this.consulta; // descarta respuestas de consultas anteriores
    this.ev.set(null);
    this.errorMsg.set('');
    if (!this.idEstado || !this.fecha) return;
    this.successMsg.set('');
    this.http.get<Evaluacion>(`${this.baseUrl}/estados-cuenta/${this.idEstado}/evaluar?fechaEvaluacion=${this.fecha}`).subscribe({
      next: (d) => { if (n === this.consulta) this.ev.set(d); },
      error: (e) => { if (n === this.consulta) this.errorMsg.set(e?.error?.message || 'No se pudo evaluar la mora.'); }
    });
  }

  pagar(v: Evaluacion): void {
    this.saving.set(true);
    this.errorMsg.set('');
    this.http.post<PagoItem>(`${this.baseUrl}/pagos`, {
      idEstadoCuenta: v.idEstadoCuenta, monto: v.totalExigible, metodoPago: this.metodo, fechaEvaluacion: v.fechaEvaluacion
    }).subscribe({
      next: () => {
        this.saving.set(false);
        this.ev.set(null);
        this.idEstado = 0;
        this.successMsg.set('Pago registrado. El estado de cuenta quedó en cero.');
        this.cargar();
      },
      error: (e) => {
        this.saving.set(false);
        this.errorMsg.set(e?.error?.message || 'No se pudo registrar el pago.');
      }
    });
  }
}
