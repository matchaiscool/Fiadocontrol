import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { simbolo } from '../../core/models/cobranza.model';

interface DashboardData {
  clientesRegistrados: number;
  creditosActivos: number;
  cuentasVencidas: number;
  ultimosMovimientos: { fecha: string; tipo: string; clienteNombre: string; moneda: string; monto: number }[];
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page-header">
      <div>
        <h1>Dashboard</h1>
        <p>Resumen general de la gestión de fiados.</p>
      </div>
    </div>
    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }
    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">Clientes registrados</div>
        <div class="kpi-value">{{ data()?.clientesRegistrados ?? '—' }}</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Créditos activos</div>
        <div class="kpi-value">{{ data()?.creditosActivos ?? '—' }}</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Clientes con deuda vencida</div>
        <div class="kpi-value">{{ data()?.cuentasVencidas ?? '—' }}</div>
      </div>
    </div>
    <div class="card">
      <div class="card-title">Últimos movimientos</div>
      <div class="table-wrapper">
        <table class="data-table">
          <thead><tr><th>Fecha</th><th>Cliente</th><th>Movimiento</th><th class="text-right">Monto</th></tr></thead>
          <tbody>
            @for (m of data()?.ultimosMovimientos ?? []; track $index) {
              <tr>
                <td>{{ m.fecha | date:'dd/MM/yyyy' }}</td>
                <td><strong>{{ m.clienteNombre }}</strong></td>
                <td><span class="badge" [class.badge-success]="m.tipo === 'PAGO'" [class.badge-info]="m.tipo === 'COMPRA'">{{ m.tipo }}</span></td>
                <td class="text-right">{{ simbolo(m.moneda) }} {{ m.monto | number:'1.2-2' }}</td>
              </tr>
            } @empty {
              <tr><td colspan="4" class="empty-state">No hay movimientos.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class DashboardComponent implements OnInit {
  private readonly http = inject(HttpClient);
  readonly simbolo = simbolo;
  readonly data = signal<DashboardData | null>(null);
  readonly errorMsg = signal('');

  ngOnInit(): void {
    this.http.get<DashboardData>(`${resolveApiBaseUrl()}/dashboard`).subscribe({
      next: (d) => this.data.set(d),
      error: (e) => this.errorMsg.set(e?.error?.message || 'No se pudo cargar el resumen.')
    });
  }
}
