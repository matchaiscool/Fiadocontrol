import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { resolveApiBaseUrl } from '../../core/services/auth.service';
import { FieldHelpComponent } from '../../shared/field-help/field-help.component';

export interface ProductoItem {
  idProducto: number;
  codigo: string;
  nombre: string;
  descripcion: string;
  marca: string;
  proveedor: string;
  unidadMedida: string;
  imagenUrl: string;
  precioContado: number;
  precioCredito: number;
  permiteFinMes: boolean;
  permiteCuotas: boolean;
  estadoActivo: boolean;
}

@Component({
  selector: 'app-catalogo',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule, FieldHelpComponent],
  template: `
    <div class="page-header">
      <div>
        <h1>Catálogo de Productos y Servicios</h1>
        <p>Gestión de ítems disponibles para venta al fiado (US03).</p>
      </div>
      <button type="button" class="btn btn-primary" (click)="nuevo()">
        {{ showForm() ? 'Cerrar formulario' : '+ Nuevo producto / servicio' }}
      </button>
    </div>

    @if (errorMsg()) { <div class="alert alert-error">{{ errorMsg() }}</div> }
    @if (successMsg()) { <div class="alert alert-success">{{ successMsg() }}</div> }

    @if (showForm()) {
      <div class="card">
        <div class="card-title">{{ editingId() ? 'Editar producto/servicio' : 'Nuevo producto/servicio' }}</div>
        <form [formGroup]="form" (ngSubmit)="guardar()">
          <div class="form-grid-3">
            <div class="form-group">
              <label>Código<app-field-help texto="Código del producto. No puede repetirse en la misma tienda." /></label>
              <input type="text" formControlName="codigo" placeholder="PROD-001" />
            </div>
            <div class="form-group">
              <label>Nombre<app-field-help texto="Nombre del producto o servicio que verá al registrar la compra." /></label>
              <input type="text" formControlName="nombre" placeholder="Nombre del producto o servicio" />
            </div>
            <div class="form-group">
              <label>Unidad de medida<app-field-help texto="Forma en que se vende: unidad, kilo, caja o servicio." /></label>
              <input type="text" formControlName="unidadMedida" placeholder="Unidad / Saco / Caja / Servicio" />
            </div>
            <div class="form-group">
              <label>Marca<app-field-help texto="Marca comercial del producto." /></label>
              <input type="text" formControlName="marca" placeholder="Marca" />
            </div>
            <div class="form-group">
              <label>Proveedor<app-field-help texto="Empresa o persona que lo abastece." /></label>
              <input type="text" formControlName="proveedor" placeholder="Proveedor" />
            </div>
            <div class="form-group">
              <label>URL de imagen<app-field-help texto="Dirección web de la foto del producto." /></label>
              <input type="text" formControlName="imagenUrl" placeholder="https://..." />
            </div>
            <div class="form-group">
              <label>Precio al contado (S/)<app-field-help texto="Precio en soles si se paga al momento." /></label>
              <input type="number" step="0.01" formControlName="precioContado" />
            </div>
            <div class="form-group">
              <label>Precio de lista a crédito (S/)<app-field-help texto="Precio en soles si se vende al fiado, sin contar intereses." /></label>
              <input type="number" step="0.01" formControlName="precioCredito" />
            </div>
            <div class="form-group">
              <label>Modalidades permitidas</label>
              <div style="display: flex; gap: 14px; padding-top: 8px;">
                <label style="font-weight: 500; cursor: pointer;">
                  <input type="checkbox" formControlName="permiteFinMes" style="width: auto;" /> Fin de mes
                </label>
                <app-field-help texto="Permite pagar todo en la fecha de pago del ciclo." />
                <label style="font-weight: 500; cursor: pointer;">
                  <input type="checkbox" formControlName="permiteCuotas" style="width: auto;" /> Cuotas
                </label>
                <app-field-help texto="Permite pagar en cuotas mensuales." />
              </div>
            </div>
          </div>

          <div class="form-group" style="margin-top: 14px;">
            <label>Descripción<app-field-help texto="Detalle breve del producto o servicio." /></label>
            <textarea rows="2" formControlName="descripcion" placeholder="Descripción breve"></textarea>
          </div>

          <div class="form-actions">
            <button type="button" class="btn btn-outline" (click)="cancelar()">Cancelar</button>
            <button type="submit" class="btn btn-success" [disabled]="saving()">
              {{ saving() ? 'Guardando...' : 'Guardar producto' }}
            </button>
          </div>
        </form>
      </div>
    }

    <div class="card">
      <div class="search-bar">
        <input type="text" [(ngModel)]="search" (ngModelChange)="cargar()" placeholder="Buscar por código, nombre o marca..." />
        <app-field-help texto="Escriba parte del dato para filtrar la lista." />
      </div>

      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>Producto</th>
              <th>Código</th>
              <th>Marca / Proveedor</th>
              <th>Unidad</th>
              <th class="text-right">Contado</th>
              <th class="text-right">Crédito</th>
              <th>Modalidades</th>
              <th>Estado</th>
              <th class="text-right">Acciones</th>
            </tr>
          </thead>
          <tbody>
            @for (p of productos(); track p.idProducto) {
              <tr>
                <td>
                  <div style="display:flex; align-items:center; gap:10px;">
                    <img [src]="p.imagenUrl || 'https://placehold.co/40x40?text=Item'" alt="" style="width:36px; height:36px; border-radius:6px; object-fit:cover; border:1px solid #E2E8F0;" />
                    <div>
                      <div style="font-weight:600;">{{ p.nombre }}</div>
                      <div style="font-size:12px; color:#64748B;">{{ p.descripcion }}</div>
                    </div>
                  </div>
                </td>
                <td><code>{{ p.codigo }}</code></td>
                <td>{{ p.marca || '-' }} / {{ p.proveedor || '-' }}</td>
                <td>{{ p.unidadMedida }}</td>
                <td class="text-right">S/ {{ p.precioContado | number:'1.2-2' }}</td>
                <td class="text-right"><strong>S/ {{ p.precioCredito | number:'1.2-2' }}</strong></td>
                <td>
                  <div style="display:flex; gap:4px; flex-wrap:wrap;">
                    @if (p.permiteFinMes) { <span class="badge badge-info">Fin de mes</span> }
                    @if (p.permiteCuotas) { <span class="badge badge-warning">Cuotas</span> }
                  </div>
                </td>
                <td>
                  <span class="badge" [class.badge-success]="p.estadoActivo" [class.badge-danger]="!p.estadoActivo">
                    {{ p.estadoActivo ? 'Activo' : 'Inactivo' }}
                  </span>
                </td>
                <td class="text-right">
                  <div style="display:flex; gap:6px; justify-content:flex-end;">
                    <button type="button" class="btn btn-outline btn-sm" (click)="editar(p)">Editar</button>
                    <button type="button" class="btn btn-outline btn-sm" (click)="toggleEstado(p)">
                      {{ p.estadoActivo ? 'Baja' : 'Activar' }}
                    </button>
                  </div>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="9" class="empty-state">No hay productos o servicios registrados.</td></tr>
            }
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class CatalogoComponent implements OnInit {
  private readonly http = inject(HttpClient);
  private readonly fb = inject(FormBuilder);
  private readonly apiUrl = `${resolveApiBaseUrl()}/productos`;

  readonly productos = signal<ProductoItem[]>([]);
  readonly showForm = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly saving = signal(false);
  readonly errorMsg = signal('');
  readonly successMsg = signal('');
  search = '';

  readonly form = this.fb.nonNullable.group({
    codigo: ['', Validators.required],
    nombre: ['', Validators.required],
    descripcion: [''],
    marca: [''],
    proveedor: [''],
    unidadMedida: ['Unidad', Validators.required],
    imagenUrl: [''],
    precioContado: [0, [Validators.required, Validators.min(0)]],
    precioCredito: [0, [Validators.required, Validators.min(0.01)]],
    permiteFinMes: [true],
    permiteCuotas: [true]
  });

  ngOnInit(): void {
    this.cargar();
  }

  cargar(): void {
    const url = this.search.trim() ? `${this.apiUrl}?q=${encodeURIComponent(this.search.trim())}` : this.apiUrl;
    this.http.get<ProductoItem[]>(url).subscribe({
      next: (data) => this.productos.set(data),
      error: (err) => this.errorMsg.set(err?.error?.message || 'Error al cargar catálogo.')
    });
  }

  nuevo(): void {
    this.editingId.set(null);
    this.form.reset({
      codigo: '', nombre: '', descripcion: '', marca: '', proveedor: '',
      unidadMedida: 'Unidad', imagenUrl: '', precioContado: 0, precioCredito: 0,
      permiteFinMes: true, permiteCuotas: true
    });
    this.showForm.update((v) => !v);
  }

  editar(p: ProductoItem): void {
    this.editingId.set(p.idProducto);
    this.form.patchValue(p);
    this.showForm.set(true);
  }

  cancelar(): void {
    this.showForm.set(false);
    this.editingId.set(null);
  }

  guardar(): void {
    if (this.form.invalid) {
      this.errorMsg.set('Complete los campos obligatorios del producto.');
      return;
    }
    this.saving.set(true);
    this.errorMsg.set('');
    const id = this.editingId();
    const req$ = id
      ? this.http.put<ProductoItem>(`${this.apiUrl}/${id}`, this.form.getRawValue())
      : this.http.post<ProductoItem>(this.apiUrl, this.form.getRawValue());

    req$.subscribe({
      next: () => {
        this.saving.set(false);
        this.successMsg.set('Producto guardado correctamente.');
        this.cancelar();
        this.cargar();
      },
      error: (err) => {
        this.saving.set(false);
        this.errorMsg.set(err?.error?.message || 'Error al guardar producto.');
      }
    });
  }

  toggleEstado(p: ProductoItem): void {
    this.http.patch<ProductoItem>(`${this.apiUrl}/${p.idProducto}/estado`, {}).subscribe({
      next: () => this.cargar()
    });
  }
}
