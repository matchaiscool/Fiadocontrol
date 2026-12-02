import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { EstadoCuentaItem, hoyLocal, simbolo } from '../../core/models/cobranza.model';
import { ClienteItem } from '../clientes/clientes-list.component';
import { EstadoDetalleComponent } from './estado-detalle.component';
import { FieldHelpComponent } from '../../shared/field-help/field-help.component';

@Component({
  selector: 'app-estados-cuenta',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, EstadoDetalleComponent, FieldHelpComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Estados de cuenta</h1>
        <p>Compras e intereses por pagar de cada cliente en su fecha de corte (US08).</p>
      </div>
      <a routerLink="/pagos" class="btn btn-outline">Ir a pagos</a>
    </div>

    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }

    <div class="card">
      <div class="card-title">Generar estado de cuenta</div>
      <div class="form-grid-3">
        <div class="form-group">
          <label>Cliente<app-field-help texto="Cliente del crédito." /></label>
          <select [(ngModel)]="idCliente" (ngModelChange)="cargar()">
            <option [ngValue]="0">Todos los clientes</option>
            @for (c of clientes(); track c.idCliente) {
              <option [ngValue]="c.idCliente">{{ c.nombres }} {{ c.apellidos }} (DNI {{ c.dni }})</option>
            }
          </select>
        </div>
        <div class="form-group">
          <label>Mes de pago<app-field-help texto="Mes en el que vence el pago." /></label>
          <input type="month" [(ngModel)]="periodo" />
        </div>
        <div class="form-group" style="justify-content:flex-end;">
          <button type="button" class="btn btn-primary" [disabled]="!idCliente || !periodo" (click)="generar()">Generar</button>
        </div>
      </div>
    </div>

    <div class="card">
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>#</th><th>Cliente</th><th>Período</th><th>Corte</th><th>Pago</th>
              <th class="text-right">Total</th><th>Estado</th><th></th>
            </tr>
          </thead>
          <tbody>
            @for (e of estados(); track e.idEstadoCuenta) {
              <tr>
                <td>{{ e.idEstadoCuenta }}</td>
                <td><strong>{{ e.clienteNombre }}</strong></td>
                <td>{{ e.periodoMes }}/{{ e.periodoAnio }}</td>
                <td>{{ e.fechaCorte | date:'dd/MM/yyyy' }}</td>
                <td>{{ e.fechaPagoPactada | date:'dd/MM/yyyy' }}</td>
                <td class="text-right">{{ simbolo(e.moneda) }} {{ e.montoTotalExigible | number:'1.2-2' }}</td>
                <td>
                  <span class="badge" [class.badge-success]="e.estado === 'PAGADO'"
                        [class.badge-danger]="e.estado === 'VENCIDO'" [class.badge-info]="e.estado === 'EMITIDO'">{{ e.estado }}</span>
                </td>
                <td class="text-right">
                  <button type="button" class="btn btn-outline btn-sm" (click)="ver(e.idEstadoCuenta)">Ver</button>
                  @if (e.estado !== 'PAGADO') {
                    <a routerLink="/pagos" [queryParams]="{ estado: e.idEstadoCuenta }" class="btn btn-success btn-sm">Cobrar</a>
                  }
                </td>
              </tr>
            } @empty {
              <tr><td colspan="8" class="empty-state">No hay estados de cuenta.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>

    @if (detalle(); as d) { <app-estado-detalle [estado]="d" /> }
  `
})
export class EstadosCuentaComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = resolveApiBaseUrl();
  readonly simbolo = simbolo;

  readonly clientes = signal<ClienteItem[]>([]);
  readonly estados = signal<EstadoCuentaItem[]>([]);
  readonly detalle = signal<EstadoCuentaItem | null>(null);
  readonly errorMsg = signal('');
  idCliente = 0;
  periodo = hoyLocal().substring(0, 7);

  ngOnInit(): void {
    this.http.get<ClienteItem[]>(`${this.baseUrl}/clientes`).subscribe({ next: (d) => this.clientes.set(d) });
    this.cargar();
  }

  cargar(): void {
    this.detalle.set(null);
    const filtro = this.idCliente ? `?idCliente=${this.idCliente}` : '';
    this.http.get<EstadoCuentaItem[]>(`${this.baseUrl}/estados-cuenta${filtro}`).subscribe({
      next: (d) => this.estados.set(d),
      error: (e) => this.fallo(e)
    });
  }

  generar(): void {
    const [anio, mes] = this.periodo.split('-').map(Number);
    this.errorMsg.set('');
    this.http.post<EstadoCuentaItem>(`${this.baseUrl}/estados-cuenta/generar`, { idCliente: this.idCliente, anio, mes }).subscribe({
      next: (d) => { this.cargar(); this.detalle.set(d); },
      error: (e) => this.fallo(e)
    });
  }

  ver(id: number): void {
    this.http.get<EstadoCuentaItem>(`${this.baseUrl}/estados-cuenta/${id}`).subscribe({
      next: (d) => this.detalle.set(d),
      error: (e) => this.fallo(e)
    });
  }

  private fallo(e: any): void {
    this.errorMsg.set(e?.error?.message || 'No se pudo completar la operación.');
  }
}
