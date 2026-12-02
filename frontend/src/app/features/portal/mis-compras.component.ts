import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { simbolo } from '../../core/models/cobranza.model';

interface Compra {
  idFiado: number;
  nombreTienda: string;
  moneda: string;
  fechaHoraCompra: string;
  modalidadPago: string;
  plazoMeses: number;
  montoPrincipal: number;
  estado: string;
  fechaPagoCiclo: string;
  detalles: { nombreProducto: string; cantidad: number }[];
  cronograma: {
    numeroCuota: number; fechaVencimiento: string; cuotaFija: number;
    interes: number; amortizacion: number; saldoFinal: number; estado: string;
  }[];
}

@Component({
  selector: 'app-mis-compras',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="page-header">
      <div><h1>Mis compras</h1><p>Compras al fiado y sus cuotas.</p></div>
    </div>
    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }
    <div class="card">
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr><th>Fecha</th><th>Tienda</th><th>Detalle</th><th>Modalidad</th><th class="text-right">Importe</th><th>Estado</th><th></th></tr>
          </thead>
          <tbody>
            @for (c of compras(); track c.idFiado) {
              <tr>
                <td>{{ c.fechaHoraCompra | date:'dd/MM/yyyy' }}</td>
                <td>{{ c.nombreTienda }}</td>
                <td>
                  @for (d of c.detalles; track $index) { <div>{{ d.nombreProducto }} x{{ d.cantidad }}</div> }
                  @empty { Compra al fiado }
                </td>
                <td>{{ c.modalidadPago === 'FIN_MES' ? 'Fin de mes' : c.plazoMeses + ' cuotas' }}</td>
                <td class="text-right">{{ simbolo(c.moneda) }} {{ c.montoPrincipal | number:'1.2-2' }}</td>
                <td><span class="badge" [class.badge-success]="c.estado === 'PAGADO'" [class.badge-warning]="c.estado !== 'PAGADO'">{{ c.estado }}</span></td>
                <td class="text-right">
                  @if (c.cronograma.length) {
                    <button type="button" class="btn btn-outline btn-sm" (click)="sel.set(c)">Ver cuotas</button>
                  } @else { Pago {{ c.fechaPagoCiclo | date:'dd/MM/yyyy' }} }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="7" class="empty-state">No tiene compras registradas.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
    @if (sel(); as c) {
      <div class="card">
        <div class="card-title">Cuotas de la compra del {{ c.fechaHoraCompra | date:'dd/MM/yyyy' }}</div>
        <div class="table-wrapper">
          <table class="data-table">
            <thead>
              <tr><th>N°</th><th>Vence</th><th class="text-right">Cuota</th><th class="text-right">Interés</th>
                <th class="text-right">Amortización</th><th class="text-right">Saldo</th><th>Estado</th></tr>
            </thead>
            <tbody>
              @for (q of c.cronograma; track q.numeroCuota) {
                <tr>
                  <td>{{ q.numeroCuota }}</td>
                  <td>{{ q.fechaVencimiento | date:'dd/MM/yyyy' }}</td>
                  <td class="text-right">{{ simbolo(c.moneda) }} {{ q.cuotaFija | number:'1.2-2' }}</td>
                  <td class="text-right">{{ simbolo(c.moneda) }} {{ q.interes | number:'1.2-2' }}</td>
                  <td class="text-right">{{ simbolo(c.moneda) }} {{ q.amortizacion | number:'1.2-2' }}</td>
                  <td class="text-right">{{ simbolo(c.moneda) }} {{ q.saldoFinal | number:'1.2-2' }}</td>
                  <td>{{ q.estado }}</td>
                </tr>
              }
            </tbody>
          </table>
        </div>
      </div>
    }
  `
})
export class MisComprasComponent implements OnInit {
  private readonly http = inject(HttpClient);
  readonly simbolo = simbolo;
  readonly compras = signal<Compra[]>([]);
  readonly sel = signal<Compra | null>(null);
  readonly errorMsg = signal('');

  ngOnInit(): void {
    this.http.get<Compra[]>(`${resolveApiBaseUrl()}/mi-cuenta/compras`).subscribe({
      next: (d) => this.compras.set(d),
      error: (e) => this.errorMsg.set(e?.error?.message || 'No se pudieron cargar sus compras.')
    });
  }
}
