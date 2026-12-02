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
      <div><h1>Mi cuenta</h1><p>Su línea de crédito y condiciones pactadas.</p></div>
    </div>
    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }
    @if (cuenta(); as c) {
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
      <a routerLink="/mis-compras" class="btn btn-outline">Ver mis compras</a>&nbsp;
      <a routerLink="/mis-estados" class="btn btn-primary">Ver mis estados de cuenta</a>
    }
  `
})
export class MiCuentaResumenComponent implements OnInit {
  private readonly http = inject(HttpClient);
  readonly simbolo = simbolo;
  readonly cuenta = signal<ClienteItem | null>(null);
  readonly errorMsg = signal('');

  ngOnInit(): void {
    this.http.get<ClienteItem>(`${resolveApiBaseUrl()}/mi-cuenta`).subscribe({
      next: (d) => this.cuenta.set(d),
      error: (e) => this.errorMsg.set(e?.error?.message || 'No se pudo cargar su cuenta.')
    });
  }
}
