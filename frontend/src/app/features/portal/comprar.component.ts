import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { simbolo } from '../../core/models/cobranza.model';
import { ProductoItem } from '../catalogo/catalogo.component';
import { ClienteItem } from '../clientes/clientes-list.component';

interface Simulacion {
  montoPrincipal: number;
  plazoMeses: number;
  fechaPagoCiclo: string;
  cuotaConstante: number;
  totalEstimado: number;
  excedeLimite: boolean;
}

@Component({
  selector: 'app-comprar',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="page-header">
      <div><h1>Comprar</h1><p>Productos de todas las tiendas. Cada compra se hace en una sola tienda.</p></div>
    </div>

    <div class="card">
      <div class="search-bar">
        <input type="text" [ngModel]="busqueda()" (ngModelChange)="busqueda.set($event)" placeholder="Buscar producto..." />
        <select [ngModel]="idTienda()" (ngModelChange)="idTienda.set($event)">
          <option [ngValue]="0">Todas las tiendas</option>
          @for (t of tiendas(); track t[0]) { <option [ngValue]="t[0]">{{ t[1] }}</option> }
        </select>
      </div>
      <div class="table-wrapper">
        <table class="data-table">
          <thead><tr><th>Producto</th><th>Tienda</th><th>Formas de pago</th><th class="text-right">Precio a crédito</th><th></th></tr></thead>
          <tbody>
            @for (p of visibles(); track p.idProducto) {
              <tr>
                <td><strong>{{ p.nombre }}</strong><div>{{ p.descripcion }}</div></td>
                <td>{{ p.nombreTienda }}</td>
                <td>{{ p.permiteFinMes ? 'Fin de mes' : '' }}{{ p.permiteFinMes && p.permiteCuotas ? ' / ' : '' }}{{ p.permiteCuotas ? 'Cuotas' : '' }}</td>
                <td class="text-right">S/ {{ p.precioCredito | number:'1.2-2' }}</td>
                <td class="text-right"><button type="button" class="btn btn-outline btn-sm" (click)="agregar(p)">Agregar</button></td>
              </tr>
            } @empty {
              <tr><td colspan="5" class="empty-state">No hay productos para mostrar.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>

    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }

    @if (carrito().length) {
      <div class="card">
        <div class="card-title">Su compra en {{ carrito()[0].producto.nombreTienda }}</div>
        <div class="table-wrapper">
          <table class="data-table">
            <thead><tr><th>Producto</th><th>Cantidad</th><th class="text-right">Subtotal</th><th></th></tr></thead>
            <tbody>
              @for (i of carrito(); track i.producto.idProducto) {
                <tr>
                  <td>{{ i.producto.nombre }}</td>
                  <td><input type="number" min="1" step="1" style="width:80px;" [(ngModel)]="i.cantidad" (ngModelChange)="simulacion.set(null)" /></td>
                  <td class="text-right">S/ {{ i.producto.precioCredito * i.cantidad | number:'1.2-2' }}</td>
                  <td class="text-right"><button type="button" class="btn btn-danger-outline btn-sm" (click)="quitar(i.producto.idProducto)">Quitar</button></td>
                </tr>
              }
            </tbody>
          </table>
        </div>

        <div class="form-grid" style="margin-top:14px;">
          <div class="form-group">
            <label>Forma de pago</label>
            <select [(ngModel)]="modalidad" (ngModelChange)="simulacion.set(null)">
              <option value="FIN_MES">Fin de mes (un solo pago)</option>
              <option value="CUOTAS_FRANCES">Cuotas mensuales</option>
            </select>
          </div>
          @if (modalidad === 'CUOTAS_FRANCES') {
            <div class="form-group">
              <label>Número de cuotas</label>
              <input type="number" min="1" [(ngModel)]="plazo" (ngModelChange)="simulacion.set(null)" />
            </div>
          }
        </div>

        @if (condiciones(); as c) {
          @if (!c.idCliente) {
            <div class="alert alert-success" style="margin-top:14px;">Es su primera compra aquí: al confirmar quedará afiliado como cliente de esta tienda.</div>
            @if (!c.dni) {
              <div class="form-grid-3">
                <div class="form-group"><label>DNI</label><input type="text" maxlength="8" [(ngModel)]="dni" /></div>
                <div class="form-group"><label>Dirección</label><input type="text" maxlength="200" [(ngModel)]="direccion" /></div>
                @if (!c.telefono) {
                  <div class="form-group"><label>Teléfono</label><input type="text" maxlength="15" [(ngModel)]="telefono" /></div>
                }
              </div>
            }
          }
          <p style="margin:14px 0;">
            Crédito disponible: <strong>{{ simbolo(c.moneda) }} {{ c.creditoDisponible | number:'1.2-2' }}</strong>.
            Interés: {{ c.tasaCompensatoria * 100 | number:'1.0-4' }} % {{ c.tipoTasa | lowercase }} {{ c.periodoTasa | lowercase }}.
            Mora: {{ c.tasaMoratoria * 100 | number:'1.0-4' }} % {{ c.tipoTasaMora | lowercase }} {{ c.periodoTasaMora | lowercase }}.
            Corte: día {{ c.diaCorte }}. Pago: día {{ c.diaPago }}. Máximo {{ c.maxMeses }} cuotas.
          </p>
        }

        @if (simulacion(); as s) {
          <div class="kpi-grid">
            <div class="kpi-card"><div class="kpi-label">Compra</div><div class="kpi-value">S/ {{ s.montoPrincipal | number:'1.2-2' }}</div></div>
            <div class="kpi-card"><div class="kpi-label">{{ modalidad === 'FIN_MES' ? 'Pago único' : s.plazoMeses + ' cuotas de' }}</div><div class="kpi-value">S/ {{ s.cuotaConstante | number:'1.2-2' }}</div></div>
            <div class="kpi-card"><div class="kpi-label">Total con intereses</div><div class="kpi-value">S/ {{ s.totalEstimado | number:'1.2-2' }}</div></div>
            <div class="kpi-card"><div class="kpi-label">Primer pago</div><div class="kpi-value">{{ s.fechaPagoCiclo | date:'dd/MM/yyyy' }}</div></div>
          </div>
          @if (s.excedeLimite) { <div class="alert alert-error">La compra supera su crédito disponible.</div> }
        }

        <div class="form-actions">
          <button type="button" class="btn btn-outline" (click)="calcular()">Calcular</button>
          <button type="button" class="btn btn-success" [disabled]="!simulacion() || simulacion()?.excedeLimite || saving()" (click)="comprar()">
            {{ saving() ? 'Comprando...' : 'Confirmar compra' }}
          </button>
        </div>
      </div>
    }
  `
})
export class ComprarComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly apiUrl = `${resolveApiBaseUrl()}/mi-cuenta`;
  readonly simbolo = simbolo;

  readonly productos = signal<ProductoItem[]>([]);
  readonly busqueda = signal('');
  readonly idTienda = signal(0);
  readonly carrito = signal<{ producto: ProductoItem; cantidad: number }[]>([]);
  readonly condiciones = signal<ClienteItem | null>(null);
  readonly simulacion = signal<Simulacion | null>(null);
  readonly saving = signal(false);
  readonly errorMsg = signal('');

  modalidad = 'FIN_MES';
  plazo = 3;
  dni = '';
  direccion = '';
  telefono = '';

  readonly tiendas = computed(() => [...new Map(this.productos().map((p) => [p.idTienda, p.nombreTienda]))]);
  readonly visibles = computed(() => {
    const q = this.busqueda().trim().toLowerCase();
    return this.productos().filter((p) =>
      (!this.idTienda() || p.idTienda === this.idTienda()) && p.nombre.toLowerCase().includes(q));
  });

  ngOnInit(): void {
    this.http.get<ProductoItem[]>(`${this.apiUrl}/catalogo`).subscribe({
      next: (d) => this.productos.set(d),
      error: (e) => this.mostrarError(e)
    });
  }

  agregar(p: ProductoItem): void {
    const actual = this.carrito();
    if (actual.length && actual[0].producto.idTienda !== p.idTienda) {
      this.errorMsg.set(`Su compra ya tiene productos de ${actual[0].producto.nombreTienda}. Termínela o quítelos para comprar en otra tienda.`);
      return;
    }
    this.errorMsg.set('');
    this.simulacion.set(null);
    if (!actual.length) {
      this.condiciones.set(null);
      this.http.get<ClienteItem>(`${this.apiUrl}/condiciones/${p.idTienda}`).subscribe({
        next: (c) => this.condiciones.set(c),
        error: (e) => this.mostrarError(e)
      });
    }
    const existe = actual.some((i) => i.producto.idProducto === p.idProducto);
    this.carrito.set(existe
      ? actual.map((i) => (i.producto.idProducto === p.idProducto ? { ...i, cantidad: i.cantidad + 1 } : i))
      : [...actual, { producto: p, cantidad: 1 }]);
  }

  quitar(idProducto: number): void {
    this.simulacion.set(null);
    this.carrito.update((c) => c.filter((i) => i.producto.idProducto !== idProducto));
  }

  calcular(): void {
    this.errorMsg.set('');
    this.http.post<Simulacion>(`${this.apiUrl}/compras/simular`, this.datos()).subscribe({
      next: (s) => this.simulacion.set(s),
      error: (e) => this.mostrarError(e)
    });
  }

  comprar(): void {
    this.saving.set(true);
    this.errorMsg.set('');
    this.http.post(`${this.apiUrl}/compras`, this.datos()).subscribe({
      next: () => this.router.navigate(['/mis-compras']),
      error: (e) => { this.saving.set(false); this.mostrarError(e); }
    });
  }

  private datos() {
    return {
      idTienda: this.carrito()[0].producto.idTienda,
      modalidadPago: this.modalidad,
      plazoMeses: this.modalidad === 'FIN_MES' ? 1 : this.plazo,
      items: this.carrito().map((i) => ({ idProducto: i.producto.idProducto, cantidad: i.cantidad })),
      dni: this.dni || null,
      direccion: this.direccion || null,
      telefono: this.telefono || null
    };
  }

  private mostrarError(e: any): void {
    this.errorMsg.set(e?.error?.message || 'No se pudo completar la operación.');
  }
}
