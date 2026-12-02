import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { EstadoCuentaItem, simbolo } from '../../core/models/cobranza.model';
import { EstadoDetalleComponent } from '../cobranza/estado-detalle.component';

@Component({
  selector: 'app-mis-estados-cuenta',
  standalone: true,
  imports: [CommonModule, EstadoDetalleComponent],
  template: `
    <div class="page-header">
      <div><h1>Mis estados de cuenta</h1><p>Montos por pagar en cada período.</p></div>
    </div>
    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }
    <div class="card">
      <div class="table-wrapper">
        <table class="data-table">
          <thead><tr><th>Tienda</th><th>Período</th><th>Fecha de pago</th><th class="text-right">Total</th><th>Estado</th><th></th></tr></thead>
          <tbody>
            @for (e of estados(); track e.idEstadoCuenta) {
              <tr>
                <td>{{ e.nombreTienda }}</td>
                <td>{{ e.periodoMes }}/{{ e.periodoAnio }}</td>
                <td>{{ e.fechaPagoPactada | date:'dd/MM/yyyy' }}</td>
                <td class="text-right">{{ simbolo(e.moneda) }} {{ e.montoTotalExigible | number:'1.2-2' }}</td>
                <td><span class="badge" [class.badge-success]="e.estado === 'PAGADO'" [class.badge-danger]="e.estado === 'VENCIDO'" [class.badge-info]="e.estado === 'EMITIDO'">{{ e.estado }}</span></td>
                <td class="text-right"><button type="button" class="btn btn-outline btn-sm" (click)="ver(e.idEstadoCuenta)">Ver</button></td>
              </tr>
            } @empty {
              <tr><td colspan="6" class="empty-state">No tiene estados de cuenta.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
    @if (detalle(); as d) {
      @if (d.estado === 'VENCIDO') { <div class="alert alert-error">Este estado está vencido. La mora se suma al momento de pagar.</div> }
      <app-estado-detalle [estado]="d" />
    }
  `
})
export class MisEstadosCuentaComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${resolveApiBaseUrl()}/mi-cuenta/estados-cuenta`;
  readonly simbolo = simbolo;
  readonly estados = signal<EstadoCuentaItem[]>([]);
  readonly detalle = signal<EstadoCuentaItem | null>(null);
  readonly errorMsg = signal('');

  ngOnInit(): void {
    this.http.get<EstadoCuentaItem[]>(this.apiUrl).subscribe({
      next: (d) => this.estados.set(d),
      error: (e) => this.errorMsg.set(e?.error?.message || 'No se pudieron cargar sus estados de cuenta.')
    });
  }

  ver(id: number): void {
    this.http.get<EstadoCuentaItem>(`${this.apiUrl}/${id}`).subscribe({
      next: (d) => this.detalle.set(d),
      error: (e) => this.errorMsg.set(e?.error?.message || 'No se pudo cargar el detalle.')
    });
  }
}
