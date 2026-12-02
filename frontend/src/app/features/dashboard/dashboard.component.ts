import { Component } from '@angular/core';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  template: `
    <div class="page-header">
      <div>
        <h1>Dashboard</h1>
        <p>Resumen general de la gestión de fiados.</p>
      </div>
    </div>
    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">Clientes registrados</div>
        <div class="kpi-value">0</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Créditos activos</div>
        <div class="kpi-value">0</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Cuentas vencidas</div>
        <div class="kpi-value">0</div>
      </div>
    </div>
  `
})
export class DashboardComponent {}
