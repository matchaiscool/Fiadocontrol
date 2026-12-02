import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { simbolo } from '../../core/models/cobranza.model';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { FieldHelpComponent } from '../../shared/field-help/field-help.component';

export interface ClienteItem {
  idCliente: number;
  idTienda: number;
  nombreTienda: string;
  nombres: string;
  apellidos: string;
  dni: string;
  direccion: string;
  telefono: string;
  email: string;
  moneda: string;
  limiteCredito: number;
  saldoUtilizado: number;
  creditoDisponible: number;
  maxMeses: number;
  tipoTasa: string;
  periodoTasa: string;
  capitalizacionDias: number;
  tasaCompensatoria: number;
  tasaMoratoria: number;
  tipoTasaMora: string;
  periodoTasaMora: string;
  capitalizacionDiasMora: number;
  diaCorte: number;
  diaPago: number;
  estadoActivo: boolean;
}

@Component({
  selector: 'app-clientes-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, FieldHelpComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Clientes</h1>
        <p>Listado de clientes registrados y sus líneas de crédito.</p>
      </div>
    </div>

    <div class="card">
      <div class="search-bar">
        <input type="text" [(ngModel)]="search" (ngModelChange)="cargar()" placeholder="Buscar cliente por DNI, nombre o teléfono..." />
        <app-field-help texto="Escriba parte del dato para filtrar la lista." />
        <a routerLink="/clientes/nuevo" class="btn btn-primary">+ Nuevo cliente</a>
      </div>

      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>DNI</th>
              <th>Nombre completo</th>
              <th>Teléfono</th>
              <th class="text-right">Límite de crédito</th>
              <th class="text-right">Saldo pendiente</th>
              <th class="text-right">Disponible</th>
              <th>Tasa pactada</th>
              <th>Corte / Pago</th>
              <th>Estado</th>
              <th class="text-right">Acciones</th>
            </tr>
          </thead>
          <tbody>
            @for (c of clientes(); track c.idCliente) {
              <tr>
                <td>{{ c.dni }}</td>
                <td><strong>{{ c.nombres }} {{ c.apellidos }}</strong></td>
                <td>{{ c.telefono }}</td>
                <td class="text-right">{{ simbolo(c.moneda) }} {{ c.limiteCredito | number:'1.2-2' }}</td>
                <td class="text-right">{{ simbolo(c.moneda) }} {{ c.saldoUtilizado | number:'1.2-2' }}</td>
                <td class="text-right">{{ simbolo(c.moneda) }} {{ c.creditoDisponible | number:'1.2-2' }}</td>
                <td>
                  {{ c.tipoTasa === 'NOMINAL' ? 'TN' : 'TE' }}
                  {{ c.periodoTasa === 'ANUAL' ? 'A' : 'M' }}
                  {{ (c.tasaCompensatoria * 100) | number:'1.2-2' }}%
                </td>
                <td>Día {{ c.diaCorte }} / {{ c.diaPago }}</td>
                <td>
                  <span class="badge"
                        [class.badge-success]="c.estadoActivo && c.saldoUtilizado === 0"
                        [class.badge-info]="c.estadoActivo && c.saldoUtilizado > 0"
                        [class.badge-danger]="!c.estadoActivo">
                    {{ !c.estadoActivo ? 'Inactivo' : (c.saldoUtilizado > 0 ? 'Con deuda' : 'Activo') }}
                  </span>
                </td>
                <td class="text-right">
                  <div style="display:flex; gap:6px; justify-content:flex-end;">
                    <a [routerLink]="['/clientes', c.idCliente, 'editar']" class="btn btn-outline btn-sm">Editar</a>
                    <button type="button" class="btn btn-outline btn-sm" (click)="toggleEstado(c)">
                      {{ c.estadoActivo ? 'Baja' : 'Activar' }}
                    </button>
                  </div>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="10" class="empty-state">No hay clientes registrados.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class ClientesListComponent implements OnInit {
  readonly simbolo = simbolo;
  private readonly http = inject(HttpClient);
  private readonly apiUrl = `${resolveApiBaseUrl()}/clientes`;

  readonly clientes = signal<ClienteItem[]>([]);
  search = '';

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    const url = this.search.trim() ? `${this.apiUrl}?q=${encodeURIComponent(this.search.trim())}` : this.apiUrl;
    this.http.get<ClienteItem[]>(url).subscribe({
      next: (data) => this.clientes.set(data)
    });
  }

  toggleEstado(c: ClienteItem): void {
    this.http.patch<ClienteItem>(`${this.apiUrl}/${c.idCliente}/estado`, {}).subscribe({
      next: () => this.cargar()
    });
  }
}
