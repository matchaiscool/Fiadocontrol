# Casos de prueba financieros

## Casos del Excel validador

Datos y resultados de `Validador de los 2 juegos de datos de prueba.xlsx`. Las tasas se muestran con 7 decimales, pero el Excel calcula con la tasa sin redondear. Los días se cuentan restando fechas reales.

### Prueba 1: pago único con mora

| Dato de entrada | Valor |
|---|---|
| Compra | 500.00 el 05/09/2026 |
| Fecha de corte | 20/09/2026 |
| Fecha de pago pactada | 26/09/2026 |
| Fecha real de pago | 01/10/2026 |
| Tasa compensatoria | TNA 24%, capitalización diaria |
| Tasa moratoria | TNA 36%, capitalización diaria |

| Resultado esperado | Valor |
|---|---|
| TED compensatoria | 0.0006667 |
| Días normales | 21 |
| Interés compensatorio | 7.05 |
| Monto vencido | 507.05 |
| TED de mora | 0.0010000 |
| Días de mora | 5 |
| Interés por mora | 2.54 |
| **Total exigible** | **509.59** |

| Orden del pago | Exigible | Pagado | Pendiente |
|---|---|---|---|
| 1. Interés por mora | 2.54 | 2.54 | 0.00 |
| 2. Interés compensatorio | 7.05 | 7.05 | 0.00 |
| 3. Capital | 500.00 | 500.00 | 0.00 |
| **Total** | **509.59** | **509.59** | **0.00** |

### Prueba 2: cuotas con gracia, método francés

| Dato de entrada | Valor |
|---|---|
| Compra | 900.00 el 15/09/2026 |
| Fecha de corte | 20/09/2026 |
| Inicio del cronograma | 26/09/2026 |
| Tasa | TEA 30% |
| Cuotas | 3 |

| Resultado esperado | Valor |
|---|---|
| TED | 0.0007291 |
| TEM de 30 días | 0.0221045 |
| Días de gracia | 11 |
| Capital con gracia | 907.24 |
| Cuota constante | 315.88 |

| N.º | Fecha | Cuota | Interés | Amortización | Saldo |
|---|---|---|---|---|---|
| 0 | 26/09/2026 | | | | 907.24 |
| 1 | 26/10/2026 | 315.88 | 20.05 | 295.83 | 611.41 |
| 2 | 26/11/2026 | 315.88 | 13.51 | 302.37 | 309.04 |
| 3 | 26/12/2026 | 315.87 | 6.83 | 309.04 | 0.00 |
| **Total** | | **947.63** | **40.39** | **907.24** | |

## Otros casos

Todos usan corte el día 20, pago el día 26 y fechas de 2026.

| Dato | Juego 1 | Juego 2 | Juego 3 |
|---|---|---|---|
| Modalidad | 3 cuotas | 2 cuotas | Fin de mes |
| Compra | 900.00 el 15/09 | 1200.00 el 22/09 | 500.00 el 10/09 |
| Tasa | TNA 24%, capitalización diaria | TNA 24%, capitalización diaria | TEA 30%; mora TNA 12%, capitalización diaria |
| TED | 0.0006667 | 0.0006667 | 0.0007291 |
| TEM | 0.0201945 | 0.0201945 | No aplica |
| Días hasta el pago | 11 | 34 | 16 |
| Capital con gracia | 906.62 | 1227.50 | No aplica |
| Cuotas | 314.49, 314.49, 314.51 | 632.40, 632.41 | No aplica |
| Interés | Incluido en cuotas | Incluido en cuotas | 5.86 |
| Mora al 06/10 | No aplica | No aplica | 1.69 por 10 días |
| Total a pagar | 943.49 | 1264.81 | 507.55 |

## Verificación con el Excel validador

Las dos hojas del Excel están en `MotorFinancieroServiceTest` y coinciden al centavo: pago único 509.59 y cuotas 315.88, 315.88 y 315.87. Como en el Excel, las tasas no se redondean antes de calcular (se muestran con 7 decimales) y los días se cuentan restando fechas reales.

## Diferencias con el documento conceptual

Estos valores del documento no salen de aplicar sus propias fórmulas y redondeos. El sistema conserva las fórmulas.

| Valor | Documento | Sistema |
|---|---|---|
| TEM, juegos 1 y 2 | 0.0201955 | 0.0201945 |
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
