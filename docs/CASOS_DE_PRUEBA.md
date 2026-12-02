# Casos de prueba financieros

Todos usan corte el día 20, pago el día 26 y fechas de 2026.

| Dato | Juego 1 | Juego 2 | Juego 3 |
|---|---|---|---|
| Modalidad | 3 cuotas | 2 cuotas | Fin de mes |
| Compra | 900.00 el 15/09 | 1200.00 el 22/09 | 500.00 el 10/09 |
| Tasa | TNA 24%, capitalización diaria | TNA 24%, capitalización diaria | TEA 30%; mora TNA 12%, capitalización diaria |
| TED | 0.0006667 | 0.0006667 | 0.0007291 |
| TEM | 0.0201956 | 0.0201956 | No aplica |
| Días hasta el pago | 11 | 34 | 16 |
| Capital con gracia | 906.62 | 1227.50 | No aplica |
| Cuotas | 314.49, 314.49, 314.51 | 632.40, 632.41 | No aplica |
| Interés | Incluido en cuotas | Incluido en cuotas | 5.86 |
| Mora al 06/10 | No aplica | No aplica | 1.69 por 10 días |
| Total a pagar | 943.49 | 1264.81 | 507.55 |

## Diferencias con el documento conceptual

Estos valores del documento no salen de aplicar sus propias fórmulas y redondeos. El sistema conserva las fórmulas.

| Valor | Documento | Sistema |
|---|---|---|
| TEM, juegos 1 y 2 | 0.0201955 | 0.0201956 |
| Cuota, juego 1 | 314.52 | 314.49 |
| Última cuota, juego 1 | 314.44 | 314.51 |
| Capital con gracia, juego 2 | 1227.51 | 1227.50 |
| Última cuota, juego 2 | 632.42 | 632.41 |
| TED, juego 3 | 0.0007290 | 0.0007291 |

Confirme estas diferencias con el docente antes de entregar.

## Otras reglas revisadas

- Se rechazan el pago parcial, el segundo pago y la compra sobre el límite.
- Se rechaza una compra nueva en un ciclo ya pagado.
- Pagar libera la línea de crédito.
- Un cliente solo ve sus propias compras y estados de cuenta.
