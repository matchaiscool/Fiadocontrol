import { Component, input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { EstadoCuentaItem, simbolo } from '../../core/models/cobranza.model';

@Component({
  selector: 'app-estado-detalle',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="card">
      <div class="card-title">
        Estado de cuenta #{{ estado().idEstadoCuenta }} — {{ estado().clienteNombre }}
        ({{ estado().periodoMes }}/{{ estado().periodoAnio }})
      </div>
      <p style="margin-bottom:12px;">
        Corte: {{ estado().fechaCorte | date:'dd/MM/yyyy' }} ·
        Fecha de pago: {{ estado().fechaPagoPactada | date:'dd/MM/yyyy' }}
      </p>
      <div class="table-wrapper">
        <table class="data-table">
          <thead>
            <tr>
              <th>Fecha compra</th><th>Descripción</th><th>Tipo</th>
              <th class="text-right">Importe</th><th class="text-right">Días</th><th class="text-right">TED</th>
              <th class="text-right">Interés</th><th class="text-right">Capital</th><th class="text-right">A pagar</th>
            </tr>
          </thead>
          <tbody>
            @for (l of estado().lineas; track l.idFiado + '-' + l.idCuota) {
              <tr>
                <td>{{ l.fechaCompra | date:'dd/MM/yyyy' }}</td>
                <td>{{ l.descripcion }}</td>
                <td><span class="badge badge-info">{{ l.tipo === 'CUOTA' ? 'Cuota' : 'Fin de mes' }}</span></td>
                <td class="text-right">{{ s() }} {{ l.importe | number:'1.2-2' }}</td>
                <td class="text-right">{{ l.diasTranscurridos }}</td>
                <td class="text-right">{{ l.ted | number:'1.7-7' }}</td>
                <td class="text-right">{{ s() }} {{ l.interesCompensatorio | number:'1.2-2' }}</td>
                <td class="text-right">{{ s() }} {{ l.capital | number:'1.2-2' }}</td>
                <td class="text-right"><strong>{{ s() }} {{ l.subtotal | number:'1.2-2' }}</strong></td>
              </tr>
            }
          </tbody>
        </table>
      </div>
      <p style="margin-top:14px; text-align:right;">
        Capital {{ s() }} {{ estado().totalCapital | number:'1.2-2' }} +
        Interés {{ s() }} {{ estado().totalInteresCompensatorio | number:'1.2-2' }} +
        Mora {{ s() }} {{ estado().totalInteresMoratorio | number:'1.2-2' }} =
        <strong>{{ s() }} {{ estado().montoTotalExigible | number:'1.2-2' }}</strong>
      </p>
    </div>
  `
})
export class EstadoDetalleComponent {
  readonly estado = input.required<EstadoCuentaItem>();
  s(): string { return simbolo(this.estado().moneda); }
}
