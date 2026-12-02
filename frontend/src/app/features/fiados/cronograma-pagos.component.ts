import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { simbolo } from '../../core/models/cobranza.model';
import { resolveApiBaseUrl } from '../../core/services/auth.service';

interface FiadoItem {
  idFiado: number;
  clienteNombre: string;
  clienteDni: string;
  moneda: string;
  fechaHoraCompra: string;
  modalidadPago: string;
  plazoMeses: number;
  montoPrincipal: number;
  diasGraciaTotal: number;
  montoCapitalizado: number;
  tasaCompensatoriaAplicada: number;
  estado: string;
  fechaPagoCiclo: string;
  cronograma: {
    idCuota: number;
    numeroCuota: number;
    fechaVencimiento: string;
    saldoInicial: number;
    cuotaFija: number;
    interes: number;
    amortizacion: number;
    saldoFinal: number;
    estado: string;
  }[];
}

@Component({
  selector: 'app-cronograma-pagos',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    @if (fiado(); as f) {
      <div class="page-header">
        <div>
          <h1>Cronograma de pagos</h1>
          <p>Detalle del plan de pagos del crédito #{{ f.idFiado }}.</p>
        </div>
        <a routerLink="/fiados/lista" class="btn btn-outline">Volver a créditos</a>
      </div>

      <div class="kpi-grid">
        <div class="kpi-card">
          <div class="kpi-label">Cliente</div>
          <div class="kpi-value" style="font-size:17px;">{{ f.clienteNombre }} (DNI {{ f.clienteDni }})</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-label">Capital / Capitalizado</div>
          <div class="kpi-value" style="font-size:20px;">{{ simbolo(f.moneda) }} {{ f.montoCapitalizado | number:'1.2-2' }}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-label">Tasa pactada</div>
          <div class="kpi-value" style="font-size:20px;">{{ (f.tasaCompensatoriaAplicada * 100) | number:'1.2-2' }} %</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-label">Número de cuotas</div>
          <div class="kpi-value" style="font-size:20px;">{{ f.plazoMeses }}</div>
        </div>
      </div>

      <div class="card">
        <div class="card-title">Plan de pagos</div>
        <div class="table-wrapper">
          <table class="data-table">
            <thead>
              <tr>
                <th>N°</th>
                <th>Fecha</th>
                <th class="text-right">Cuota</th>
                <th class="text-right">Interés</th>
                <th class="text-right">Amortización</th>
                <th class="text-right">Saldo</th>
                <th>Estado</th>
              </tr>
            </thead>
            <tbody>
              @for (c of f.cronograma; track c.numeroCuota) {
                <tr>
                  <td>{{ c.numeroCuota }}</td>
                  <td>{{ c.fechaVencimiento }}</td>
                  <td class="text-right">{{ simbolo(f.moneda) }} {{ c.cuotaFija | number:'1.2-2' }}</td>
                  <td class="text-right">{{ simbolo(f.moneda) }} {{ c.interes | number:'1.2-2' }}</td>
                  <td class="text-right">{{ simbolo(f.moneda) }} {{ c.amortizacion | number:'1.2-2' }}</td>
                  <td class="text-right">{{ simbolo(f.moneda) }} {{ c.saldoFinal | number:'1.2-2' }}</td>
                  <td>
                    <span class="badge" [class.badge-success]="c.estado === 'PAGADO'" [class.badge-info]="c.estado === 'PENDIENTE'">
                      {{ c.estado }}
                    </span>
                  </td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    } @else {
      <div class="page-header">
        <div>
          <h1>Créditos registrados</h1>
          <p>Historial de compras al fiado en modalidad Fin de Mes y Cuotas.</p>
        </div>
        <a routerLink="/fiados/nuevo" class="btn btn-primary">+ Nuevo crédito</a>
      </div>

      <div class="card">
        <div class="table-wrapper">
          <table class="data-table">
            <thead>
              <tr>
                <th>#</th>
                <th>Cliente</th>
                <th>Fecha compra</th>
                <th>Modalidad</th>
                <th>Plazo</th>
                <th class="text-right">Capital (P₀)</th>
                <th class="text-right">Capitalizado</th>
                <th>Estado</th>
                <th class="text-right">Cronograma</th>
              </tr>
            </thead>
            <tbody>
              @for (f of lista(); track f.idFiado) {
                <tr>
                  <td>{{ f.idFiado }}</td>
                  <td><strong>{{ f.clienteNombre }}</strong></td>
                  <td>{{ f.fechaHoraCompra | date:'dd/MM/yyyy' }}</td>
                  <td><span class="badge badge-info">{{ f.modalidadPago }}</span></td>
                  <td>{{ f.plazoMeses }}</td>
                  <td class="text-right">{{ simbolo(f.moneda) }} {{ f.montoPrincipal | number:'1.2-2' }}</td>
                  <td class="text-right">{{ simbolo(f.moneda) }} {{ f.montoCapitalizado | number:'1.2-2' }}</td>
                  <td>
                    <span class="badge" [class.badge-success]="f.estado === 'PAGADO'" [class.badge-warning]="f.estado === 'ACTIVO'">
                      {{ f.estado }}
                    </span>
                  </td>
                  <td class="text-right">
                    @if (f.modalidadPago === 'CUOTAS_FRANCES') {
                      <a [routerLink]="['/fiados', f.idFiado, 'cronograma']" class="btn btn-outline btn-sm">Ver plan</a>
                    } @else {
                      <span style="color:#64748B; font-size:12px;">Pago {{ f.fechaPagoCiclo }}</span>
                    }
                  </td>
                </tr>
              } @empty {
                <tr><td colspan="9" class="empty-state">No hay créditos registrados.</td></tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    }
  `
})
export class CronogramaPagosComponent implements OnInit {
  readonly simbolo = simbolo;
  private readonly http = inject(HttpClient);
  private readonly route = inject(ActivatedRoute);
  private readonly apiUrl = `${resolveApiBaseUrl()}/fiados`;

  readonly fiado = signal<FiadoItem | null>(null);
  readonly lista = signal<FiadoItem[]>([]);

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.http.get<FiadoItem>(`${this.apiUrl}/${id}`).subscribe({
        next: (data) => this.fiado.set(data)
      });
    } else {
      this.http.get<FiadoItem[]>(this.apiUrl).subscribe({
        next: (data) => this.lista.set(data)
      });
    }
  }
}
