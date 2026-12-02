import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { toSignal } from '@angular/core/rxjs-interop';
import { HttpClient } from '@angular/common/http';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { hoyLocal, simbolo } from '../../core/models/cobranza.model';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { ClienteItem } from '../clientes/clientes-list.component';
import { ProductoItem } from '../catalogo/catalogo.component';
import { FieldHelpComponent } from '../../shared/field-help/field-help.component';

interface CuotaSim {
  numeroCuota: number;
  fechaVencimiento: string;
  saldoInicial: number;
  cuotaFija: number;
  interes: number;
  amortizacion: number;
  saldoFinal: number;
  estado: string;
}

interface SimulacionRes {
  idCliente: number;
  clienteNombre: string;
  moneda: string;
  limiteCredito: number;
  saldoUtilizado: number;
  creditoDisponible: number;
  excedeLimite: boolean;
  modalidadPago: string;
  plazoMeses: number;
  fechaCompra: string;
  fechaPagoCiclo: string;
  ted: number;
  tem: number;
  diasGraciaTotal: number;
  montoPrincipal: number;
  montoCapitalizado: number;
  interesCompensatorioEstimado: number;
  cuotaConstante: number;
  totalEstimado: number;
  cronograma: CuotaSim[];
}

interface CartItem {
  producto: ProductoItem;
  cantidad: number;
}

@Component({
  selector: 'app-registrar-fiado',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule, RouterLink, FieldHelpComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Registrar crédito</h1>
        <p>Simulación y registro de compras al fiado en modalidad Fin de Mes o Cuotas (US05, US06, US07).</p>
      </div>
      <a routerLink="/fiados/lista" class="btn btn-outline">Ver créditos registrados</a>
    </div>

    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }
    @if (successMsg()) { <div class="alert alert-success">{{ successMsg() }}</div> }

    <div class="fiado-grid">
      <div class="card">
        <form [formGroup]="form">
          <div class="form-group">
            <label>Cliente<app-field-help texto="Cliente del crédito." /></label>
            <select formControlName="idCliente" (change)="onClienteChange()">
              <option [ngValue]="0">Seleccione un cliente</option>
              @for (c of clientes(); track c.idCliente) {
                <option [ngValue]="c.idCliente">
                  {{ c.nombres }} {{ c.apellidos }} (DNI {{ c.dni }} - Disp: {{ simbolo(c.moneda) }} {{ c.creditoDisponible | number:'1.2-2' }})
                </option>
              }
            </select>
          </div>

          <div class="form-grid" style="margin-top: 14px;">
            <div class="form-group">
              <label>Modalidad de pago<app-field-help texto="Fin de mes: un solo pago. Cuotas: pagos mensuales con método francés." /></label>
              <select formControlName="modalidadPago">
                <option value="CUOTAS_FRANCES">Cuotas Mensuales (Método Francés)</option>
                <option value="FIN_MES">Fin de Mes</option>
              </select>
            </div>
            <div class="form-group">
              <label>N° cuotas (meses)<app-field-help texto="Número de cuotas. No puede superar el plazo máximo del cliente." /></label>
              <input type="number" min="1" formControlName="plazoMeses" [readonly]="form.controls.modalidadPago.value === 'FIN_MES'" />
            </div>
            <div class="form-group">
              <label>Fecha de compra (simulación)<app-field-help texto="Fecha de la compra. Determina el ciclo y los días de interés." /></label>
              <input type="date" formControlName="fechaCompra" />
            </div>
            <div class="form-group">
              <label>Monto directo (si no usa catálogo)<app-field-help texto="Importe de la compra cuando no se eligen productos del catálogo." /></label>
              <input type="number" step="0.01" formControlName="montoDirecto" placeholder="0.00" />
            </div>
          </div>

          @if (moneda() === 'USD') {
            <div class="form-group" style="margin-top: 14px;">
              <label>Tipo de cambio (S/ por US$ 1)<app-field-help texto="Convierte los precios del catálogo de soles a dólares. El monto directo ya va en dólares." /></label>
              <input type="number" min="1" step="0.001" formControlName="tipoCambio" (input)="simulacion.set(null)" placeholder="Tipo de cambio de hoy" />
            </div>
          }

          <div class="card-title" style="margin-top: 20px;">Agregar productos del catálogo</div>
          <div style="display:flex; gap:10px; align-items:flex-end; flex-wrap:wrap;">
            <div class="form-group" style="flex:1; min-width:200px;">
              <label>Producto / Servicio<app-field-help texto="Producto o servicio que se agregará a la compra." /></label>
              <select [(ngModel)]="selectedProdId" [ngModelOptions]="{standalone: true}">
                <option [ngValue]="0">Seleccione un producto...</option>
                @for (p of productos(); track p.idProducto) {
                  <option [ngValue]="p.idProducto">{{ p.codigo }} - {{ p.nombre }} (S/ {{ p.precioCredito | number:'1.2-2' }})</option>
                }
              </select>
            </div>
            <div class="form-group" style="width:100px;">
              <label>Cantidad<app-field-help texto="Cantidad que se lleva el cliente." /></label>
              <input type="number" min="1" [(ngModel)]="selectedQty" [ngModelOptions]="{standalone: true}" />
            </div>
            <button type="button" class="btn btn-outline" (click)="agregarItem()">+ Agregar</button>
          </div>

          @if (cart().length > 0) {
            <div class="table-wrapper" style="margin-top: 12px;">
              <table class="data-table">
                <thead>
                  <tr>
                    <th>Producto</th>
                    <th class="text-right">Cant.</th>
                    <th class="text-right">P. Crédito</th>
                    <th class="text-right">Subtotal</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  @for (item of cart(); track item.producto.idProducto) {
                    <tr>
                      <td>{{ item.producto.nombre }}</td>
                      <td class="text-right">{{ item.cantidad }}</td>
                      <td class="text-right">{{ simbolo(moneda()) }} {{ convertir(item.producto.precioCredito) | number:'1.2-2' }}</td>
                      <td class="text-right">{{ simbolo(moneda()) }} {{ convertir(item.producto.precioCredito * item.cantidad) | number:'1.2-2' }}</td>
                      <td class="text-right">
                        <button type="button" class="btn btn-danger-outline btn-sm" (click)="quitarItem(item.producto.idProducto)">Quitar</button>
                      </td>
                    </tr>
                  }
                </tbody>
              </table>
            </div>
          }

          <div class="form-actions">
            <button type="button" class="btn btn-outline" (click)="simular()">Calcular</button>
            <button type="button" class="btn btn-success" [disabled]="saving()" (click)="guardar()">
              {{ saving() ? 'Registrando...' : 'Guardar crédito' }}
            </button>
          </div>
        </form>
      </div>

      <div class="card">
        <div class="card-title">Resumen</div>
        <div class="summary-list">
          <div class="summary-row">
            <span>Monto principal (P₀):</span>
            <strong>{{ simbolo(moneda()) }} {{ (simulacion()?.montoPrincipal ?? montoCalculado()) | number:'1.2-2' }}</strong>
          </div>
          <div class="summary-row">
            <span>Días de gracia / ciclo (d):</span>
            <strong>{{ simulacion()?.diasGraciaTotal ?? 0 }} días</strong>
          </div>
          <div class="summary-row">
            <span>Capital actualizado (P_cap):</span>
            <strong>{{ simbolo(moneda()) }} {{ (simulacion()?.montoCapitalizado ?? 0) | number:'1.2-2' }}</strong>
          </div>
          <div class="summary-row">
            <span>TED (7 decimales):</span>
            <strong>{{ (simulacion()?.ted ?? 0) | number:'1.7-7' }}</strong>
          </div>
          <div class="summary-row">
            <span>TEM (7 decimales):</span>
            <strong>{{ (simulacion()?.tem ?? 0) | number:'1.7-7' }}</strong>
          </div>
          <div class="summary-row">
            <span>Cuotas:</span>
            <strong>{{ simulacion()?.plazoMeses ?? (form.controls.modalidadPago.value === 'FIN_MES' ? 1 : form.controls.plazoMeses.value) }}</strong>
          </div>
          <div class="summary-row">
            <span>Cuota / Exigible ciclo:</span>
            <strong>{{ simbolo(moneda()) }} {{ (simulacion()?.cuotaConstante ?? 0) | number:'1.2-2' }}</strong>
          </div>
          <div class="summary-row">
            <span>Total estimado:</span>
            <strong>{{ simbolo(moneda()) }} {{ (simulacion()?.totalEstimado ?? 0) | number:'1.2-2' }}</strong>
          </div>
        </div>

        @if (simulacion()?.excedeLimite) {
          <div class="alert alert-error" style="margin-top:14px;">
            El monto excede la línea disponible ({{ simbolo(moneda()) }} {{ simulacion()?.creditoDisponible | number:'1.2-2' }}).
          </div>
        }
      </div>
    </div>

    <div class="card">
      <div class="card-title">Cronograma preliminar</div>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>Cuota</th>
              <th>Fecha</th>
              <th class="text-right">Saldo Inicial</th>
              <th class="text-right">Interés</th>
              <th class="text-right">Amortización</th>
              <th class="text-right">Monto</th>
              <th class="text-right">Saldo Final</th>
              <th>Estado</th>
            </tr>
          </thead>
          <tbody>
            @for (c of simulacion()?.cronograma ?? []; track c.numeroCuota) {
              <tr>
                <td>{{ c.numeroCuota }}</td>
                <td>{{ c.fechaVencimiento }}</td>
                <td class="text-right">{{ simbolo(moneda()) }} {{ c.saldoInicial | number:'1.2-2' }}</td>
                <td class="text-right">{{ simbolo(moneda()) }} {{ c.interes | number:'1.2-2' }}</td>
                <td class="text-right">{{ simbolo(moneda()) }} {{ c.amortizacion | number:'1.2-2' }}</td>
                <td class="text-right"><strong>{{ simbolo(moneda()) }} {{ c.cuotaFija | number:'1.2-2' }}</strong></td>
                <td class="text-right">{{ simbolo(moneda()) }} {{ c.saldoFinal | number:'1.2-2' }}</td>
                <td><span class="badge badge-info">{{ c.estado }}</span></td>
              </tr>
            } @empty {
              <tr><td colspan="8" class="empty-state">No hay cuotas para mostrar. Presione "Calcular" para previsualizar.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `,
  styles: [`
    .fiado-grid {
      display: grid;
      grid-template-columns: 1.6fr 1fr;
      gap: 20px;
      align-items: start;
      @media (max-width: 960px) { grid-template-columns: 1fr; }
    }
    .summary-list {
      display: flex;
      flex-direction: column;
      gap: 10px;
    }
    .summary-row {
      display: flex;
      justify-content: space-between;
      align-items: center;
      background: #F1F5F9;
      padding: 10px 14px;
      border-radius: 7px;
      font-size: 13.5px;
    }
  `]
})
export class RegistrarFiadoComponent implements OnInit {
  readonly simbolo = simbolo;
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly baseUrl = resolveApiBaseUrl();

  readonly clientes = signal<ClienteItem[]>([]);
  readonly productos = signal<ProductoItem[]>([]);
  readonly cart = signal<CartItem[]>([]);
  readonly simulacion = signal<SimulacionRes | null>(null);
  readonly saving = signal(false);
  readonly errorMsg = signal('');
  readonly successMsg = signal('');

  selectedProdId = 0;
  selectedQty = 1;

  readonly form = this.fb.nonNullable.group({
    idCliente: [0, [Validators.required, Validators.min(1)]],
    modalidadPago: ['CUOTAS_FRANCES', Validators.required],
    plazoMeses: [3, [Validators.required, Validators.min(1)]],
    fechaCompra: [hoyLocal(), Validators.required],
    montoDirecto: [0],
    tipoCambio: [null as number | null]
  });

  private readonly valores = toSignal(this.form.valueChanges, { initialValue: this.form.value });
  readonly moneda = computed(() => this.clientes().find((c) => c.idCliente === this.valores().idCliente)?.moneda);

  readonly montoCalculado = computed(() => {
    const itemsTotal = this.cart().reduce((acc, i) => acc + this.convertir(i.producto.precioCredito * i.cantidad), 0);
    return itemsTotal > 0 ? itemsTotal : Number(this.valores().montoDirecto || 0);
  });

  /** Pasa un precio del catálogo (soles) a la moneda del cliente, con 2 decimales. */
  convertir(soles: number): number {
    const tc = this.moneda() === 'USD' ? Number(this.valores().tipoCambio) : 1;
    return tc > 0 ? Math.round((soles / tc + Number.EPSILON) * 100) / 100 : 0;
  }

  ngOnInit(): void {
    this.http.get<ClienteItem[]>(`${this.baseUrl}/clientes`).subscribe({
      next: (data) => this.clientes.set(data.filter((c) => c.estadoActivo))
    });
    this.http.get<ProductoItem[]>(`${this.baseUrl}/productos`).subscribe({
      next: (data) => this.productos.set(data.filter((p) => p.estadoActivo))
    });
  }

  onClienteChange(): void {
    this.simulacion.set(null);
  }

  agregarItem(): void {
    const prod = this.productos().find((p) => p.idProducto === Number(this.selectedProdId));
    if (!prod || this.selectedQty <= 0) return;
    this.cart.update((list) => {
      const existing = list.find((i) => i.producto.idProducto === prod.idProducto);
      if (existing) {
        return list.map((i) =>
          i.producto.idProducto === prod.idProducto ? { ...i, cantidad: i.cantidad + this.selectedQty } : i
        );
      }
      return [...list, { producto: prod, cantidad: this.selectedQty }];
    });
    this.selectedProdId = 0;
    this.selectedQty = 1;
  }

  quitarItem(idProducto: number): void {
    this.cart.update((list) => list.filter((i) => i.producto.idProducto !== idProducto));
  }

  private buildPayload() {
    const v = this.form.getRawValue();
    return {
      idCliente: Number(v.idCliente),
      modalidadPago: v.modalidadPago,
      plazoMeses: v.modalidadPago === 'FIN_MES' ? 1 : Number(v.plazoMeses),
      fechaCompra: v.fechaCompra,
      tipoCambio: this.moneda() === 'USD' ? v.tipoCambio : null,
      montoDirecto: this.cart().length === 0 ? Number(v.montoDirecto) : null,
      items: this.cart().map((i) => ({ idProducto: i.producto.idProducto, cantidad: i.cantidad }))
    };
  }

  simular(): void {
    if (!this.form.controls.idCliente.value) {
      this.errorMsg.set('Seleccione un cliente para simular.');
      return;
    }
    this.errorMsg.set('');
    this.http.post<SimulacionRes>(`${this.baseUrl}/fiados/simular`, this.buildPayload()).subscribe({
      next: (res) => this.simulacion.set(res),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Error al simular el crédito.')
    });
  }

  guardar(): void {
    if (!this.form.controls.idCliente.value) {
      this.errorMsg.set('Seleccione un cliente.');
      return;
    }
    this.saving.set(true);
    this.errorMsg.set('');
    this.http.post<any>(`${this.baseUrl}/fiados`, this.buildPayload()).subscribe({
      next: (res) => {
        this.saving.set(false);
        this.successMsg.set('Compra al fiado registrada correctamente.');
        if (res.modalidadPago === 'CUOTAS_FRANCES') {
          this.router.navigate(['/fiados', res.idFiado, 'cronograma']);
        } else {
          this.router.navigate(['/fiados/lista']);
        }
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(err?.error?.message || 'Error al registrar el crédito.');
      }
    });
  }
}
