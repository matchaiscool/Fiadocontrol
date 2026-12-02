export interface LineaEstado {
  idFiado: number;
  idCuota: number | null;
  tipo: string;
  fechaCompra: string;
  descripcion: string;
  importe: number;
  diasTranscurridos: number;
  ted: number;
  interesCompensatorio: number;
  capital: number;
  subtotal: number;
}

export interface EstadoCuentaItem {
  idEstadoCuenta: number;
  nombreTienda: string;
  idCliente: number;
  clienteNombre: string;
  clienteDni: string;
  moneda: string;
  periodoMes: number;
  periodoAnio: number;
  fechaCorte: string;
  fechaPagoPactada: string;
  totalCapital: number;
  totalInteresCompensatorio: number;
  totalInteresMoratorio: number;
  montoTotalExigible: number;
  estado: string;
  lineas: LineaEstado[];
}

export interface Evaluacion {
  idEstadoCuenta: number;
  moneda: string;
  fechaPagoPactada: string;
  fechaEvaluacion: string;
  diasMora: number;
  tedMora: number;
  saldoVencido: number;
  interesMoratorio: number;
  interesCompensatorio: number;
  capital: number;
  totalExigible: number;
}

export interface PagoItem {
  idPago: number;
  idEstadoCuenta: number;
  clienteNombre: string;
  moneda: string;
  fechaPago: string;
  diasMora: number;
  montoMoraPagado: number;
  montoInteresPagado: number;
  montoCapitalPagado: number;
  montoTotalPagado: number;
  metodoPago: string;
}

export const simbolo = (moneda: string | undefined): string => (moneda === 'USD' ? '$' : 'S/');

/** Fecha local en formato YYYY-MM-DD (toISOString usaría UTC). */
export function hoyLocal(): string {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}
