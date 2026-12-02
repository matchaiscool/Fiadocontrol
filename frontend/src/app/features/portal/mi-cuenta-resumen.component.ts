import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { simbolo } from '../../core/models/cobranza.model';
import { ClienteItem } from '../clientes/clientes-list.component';

@Component({
  selector: 'app-mi-cuenta-resumen',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="page-header">
      <div><h1>Mi cuenta</h1><p>Su línea de crédito en cada tienda.</p></div>
    </div>
    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }
    @for (c of cuentas(); track c.idCliente) {
      <h2 style="font-size:17px; margin:0 0 12px;">{{ c.nombreTienda }}</h2>
      <div class="kpi-grid">
        <div class="kpi-card"><div class="kpi-label">Línea de crédito</div><div class="kpi-value">{{ simbolo(c.moneda) }} {{ c.limiteCredito | number:'1.2-2' }}</div></div>
        <div class="kpi-card"><div class="kpi-label">Utilizado</div><div class="kpi-value">{{ simbolo(c.moneda) }} {{ c.saldoUtilizado | number:'1.2-2' }}</div></div>
        <div class="kpi-card"><div class="kpi-label">Disponible</div><div class="kpi-value">{{ simbolo(c.moneda) }} {{ c.creditoDisponible | number:'1.2-2' }}</div></div>
      </div>
      <div class="card">
        <div class="card-title">Condiciones</div>
        <div class="table-wrapper">
          <table class="data-table">
            <tbody>
              <tr><td>Tasa compensatoria</td><td>{{ c.tasaCompensatoria * 100 | number:'1.2-6' }} % {{ c.tipoTasa }} {{ c.periodoTasa }}</td></tr>
              <tr><td>Tasa moratoria</td><td>{{ c.tasaMoratoria * 100 | number:'1.2-6' }} % {{ c.tipoTasaMora }} {{ c.periodoTasaMora }}</td></tr>
              <tr><td>Día de corte</td><td>{{ c.diaCorte }} de cada mes</td></tr>
              <tr><td>Día de pago</td><td>{{ c.diaPago }} de cada mes</td></tr>
              <tr><td>Plazo máximo</td><td>{{ c.maxMeses }} meses</td></tr>
            </tbody>
          </table>
        </div>
      </div>
    } @empty {
      @if (cargado()) { <div class="card empty-state">Aún no es cliente de ninguna tienda. Al hacer su primera compra quedará afiliado.</div> }
    }
    <a routerLink="/comprar" class="btn btn-primary">Comprar</a>&nbsp;
    <a routerLink="/mis-compras" class="btn btn-outline">Ver mis compras</a>&nbsp;
    <a routerLink="/mis-estados" class="btn btn-outline">Ver mis estados de cuenta</a>
  `
})
export class MiCuentaResumenComponent implements OnInit {
  private readonly http = inject(HttpClient);
  readonly simbolo = simbolo;
  readonly cuentas = signal<ClienteItem[]>([]);
  readonly cargado = signal(false);
  readonly errorMsg = signal('');

  ngOnInit(): void {
    this.http.get<ClienteItem[]>(`${resolveApiBaseUrl()}/mi-cuenta`).subscribe({
      next: (d) => { this.cuentas.set(d); this.cargado.set(true); },
      error: (e) => this.errorMsg.set(e?.error?.message || 'No se pudo cargar su cuenta.')
    });
  }
}
