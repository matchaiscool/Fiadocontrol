# Plantilla de apoyo para el informe Word

Copie cada sección al informe y complete lo marcado como **[COMPLETAR]**.

## 1. Datos del trabajo

- Integrantes: **[COMPLETAR]**
- URL de la aplicación: **[COMPLETAR]**
- Observaciones del Hito 1 y cómo se corrigieron: **[COMPLETAR]**

## 2. Diccionario de datos

Los datos provienen de `database/fiadocontrol.sql`.

### `usuarios`

| Campo | Tipo | Reglas |
|---|---|---|
| `id_usuario` | SERIAL | PRIMARY KEY |
| `username` | VARCHAR(50) | NOT NULL UNIQUE |
| `email` | VARCHAR(120) | NOT NULL UNIQUE |
| `password_hash` | VARCHAR(255) | NOT NULL |
| `rol` | VARCHAR(20) | NOT NULL CHECK (rol IN ('ADMIN_SISTEMA', 'ADMIN_TIENDA', 'CLIENTE')) |
| `estado_activo` | BOOLEAN | NOT NULL DEFAULT TRUE |
| `fecha_creacion` | TIMESTAMP | NOT NULL DEFAULT CURRENT_TIMESTAMP |
| `nombres` | VARCHAR(80) | Opcional |
| `apellidos` | VARCHAR(80) | Opcional |
| `telefono` | VARCHAR(15) | Opcional |

### `tiendas`

| Campo | Tipo | Reglas |
|---|---|---|
| `id_tienda` | SERIAL | PRIMARY KEY |
| `id_usuario_admin` | INT | NOT NULL UNIQUE REFERENCES usuarios(id_usuario) |
| `nombre_comercial` | VARCHAR(120) | NOT NULL |
| `giro_negocio` | VARCHAR(60) | NOT NULL |
| `ruc_comerciante` | CHAR(11) | NOT NULL UNIQUE |
| `dni_comerciante` | CHAR(8) | NOT NULL |
| `direccion` | VARCHAR(200) | NOT NULL |
| `telefono` | VARCHAR(15) | NOT NULL |
| `estado_activo` | BOOLEAN | NOT NULL DEFAULT TRUE |

### `productos_servicios`

| Campo | Tipo | Reglas |
|---|---|---|
| `id_producto` | SERIAL | PRIMARY KEY |
| `id_tienda` | INT | NOT NULL REFERENCES tiendas(id_tienda) |
| `codigo` | VARCHAR(30) | NOT NULL |
| `nombre` | VARCHAR(120) | NOT NULL |
| `descripcion` | TEXT | Opcional |
| `marca` | VARCHAR(60) | Opcional |
| `proveedor` | VARCHAR(100) | Opcional |
| `unidad_medida` | VARCHAR(30) | NOT NULL |
| `imagen_url` | TEXT | Opcional |
| `precio_contado` | NUMERIC(12, 2) | NOT NULL CHECK (precio_contado >= 0) |
| `precio_credito` | NUMERIC(12, 2) | NOT NULL CHECK (precio_credito >= 0) |
| `permite_fin_mes` | BOOLEAN | NOT NULL DEFAULT TRUE |
| `permite_cuotas` | BOOLEAN | NOT NULL DEFAULT TRUE |
| `estado_activo` | BOOLEAN | NOT NULL DEFAULT TRUE |

Regla de tabla: `CONSTRAINT uq_producto_codigo_tienda UNIQUE (id_tienda, codigo)`

### `clientes`

| Campo | Tipo | Reglas |
|---|---|---|
| `id_cliente` | SERIAL | PRIMARY KEY |
| `id_usuario` | INT | NOT NULL REFERENCES usuarios(id_usuario) |
| `id_tienda` | INT | NOT NULL REFERENCES tiendas(id_tienda) |
| `nombres` | VARCHAR(80) | NOT NULL |
| `apellidos` | VARCHAR(80) | NOT NULL |
| `dni` | CHAR(8) | NOT NULL |
| `direccion` | VARCHAR(200) | NOT NULL |
| `telefono` | VARCHAR(15) | NOT NULL |
| `moneda` | CHAR(3) | NOT NULL DEFAULT 'PEN' CHECK (moneda IN ('PEN', 'USD')) |
| `limite_credito` | NUMERIC(12, 2) | NOT NULL CHECK (limite_credito > 0) |
| `saldo_utilizado` | NUMERIC(12, 2) | NOT NULL DEFAULT 0.00 CHECK (saldo_utilizado >= 0) |
| `max_meses` | INT | NOT NULL DEFAULT 12 CHECK (max_meses >= 1) |
| `tipo_tasa` | VARCHAR(10) | NOT NULL CHECK (tipo_tasa IN ('NOMINAL', 'EFECTIVA')) |
| `periodo_tasa` | VARCHAR(10) | NOT NULL CHECK (periodo_tasa IN ('ANUAL', 'MENSUAL')) |
| `capitalizacion_dias` | INT | NOT NULL DEFAULT 1 |
| `tasa_compensatoria` | NUMERIC(14, 8) | NOT NULL CHECK (tasa_compensatoria >= 0) |
| `tasa_moratoria` | NUMERIC(14, 8) | NOT NULL CHECK (tasa_moratoria >= 0) |
| `tipo_tasa_mora` | VARCHAR(10) | NOT NULL DEFAULT 'NOMINAL' CHECK (tipo_tasa_mora IN ('NOMINAL', 'EFECTIVA')) |
| `periodo_tasa_mora` | VARCHAR(10) | NOT NULL DEFAULT 'ANUAL' CHECK (periodo_tasa_mora IN ('ANUAL', 'MENSUAL')) |
| `capitalizacion_dias_mora` | INT | NOT NULL DEFAULT 1 |
| `dia_corte` | INT | NOT NULL CHECK (dia_corte BETWEEN 1 AND 30) |
| `dia_pago` | INT | NOT NULL CHECK (dia_pago BETWEEN 1 AND 30) |
| `estado_activo` | BOOLEAN | NOT NULL DEFAULT TRUE |

Regla de tabla: `CONSTRAINT uq_cliente_dni_tienda UNIQUE (id_tienda, dni)`

Índice único: `uq_cliente_usuario_tienda (id_usuario, id_tienda)`

### `estados_cuenta`

| Campo | Tipo | Reglas |
|---|---|---|
| `id_estado_cuenta` | SERIAL | PRIMARY KEY |
| `id_cliente` | INT | NOT NULL REFERENCES clientes(id_cliente) |
| `id_tienda` | INT | NOT NULL REFERENCES tiendas(id_tienda) |
| `periodo_mes` | INT | NOT NULL CHECK (periodo_mes BETWEEN 1 AND 12) |
| `periodo_anio` | INT | NOT NULL CHECK (periodo_anio >= 2020) |
| `fecha_corte` | DATE | NOT NULL |
| `fecha_pago_pactada` | DATE | NOT NULL |
| `total_capital` | NUMERIC(12, 2) | NOT NULL DEFAULT 0.00 |
| `total_interes_compensatorio` | NUMERIC(12, 2) | NOT NULL DEFAULT 0.00 |
| `total_interes_moratorio` | NUMERIC(12, 2) | NOT NULL DEFAULT 0.00 |
| `monto_total_exigible` | NUMERIC(12, 2) | NOT NULL DEFAULT 0.00 |
| `estado` | VARCHAR(20) | NOT NULL DEFAULT 'EMITIDO' CHECK (estado IN ('EMITIDO', 'PAGADO', 'VENCIDO')) |

Regla de tabla: `CONSTRAINT uq_estado_cuenta_periodo UNIQUE (id_cliente, periodo_mes, periodo_anio)`

### `fiados`

| Campo | Tipo | Reglas |
|---|---|---|
| `id_fiado` | SERIAL | PRIMARY KEY |
| `id_cliente` | INT | NOT NULL REFERENCES clientes(id_cliente) |
| `id_tienda` | INT | NOT NULL REFERENCES tiendas(id_tienda) |
| `fecha_hora_compra` | TIMESTAMP | NOT NULL DEFAULT CURRENT_TIMESTAMP |
| `modalidad_pago` | VARCHAR(20) | NOT NULL CHECK (modalidad_pago IN ('FIN_MES', 'CUOTAS_FRANCES')) |
| `plazo_meses` | INT | NOT NULL DEFAULT 1 CHECK (plazo_meses >= 1) |
| `monto_principal` | NUMERIC(12, 2) | NOT NULL CHECK (monto_principal > 0) |
| `dias_gracia_total` | INT | NOT NULL DEFAULT 0 |
| `monto_capitalizado` | NUMERIC(12, 2) | NOT NULL |
| `tasa_compensatoria_aplicada` | NUMERIC(14, 8) | NOT NULL |
| `estado` | VARCHAR(20) | NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO', 'PAGADO', 'VENCIDO')) |
| `id_estado_cuenta` | INT | REFERENCES estados_cuenta(id_estado_cuenta) |
| `fecha_pago_ciclo` | DATE | NOT NULL |
| `ted_aplicada` | NUMERIC(10, 7) | Opcional. Tasa diaria usada en la compra |

### `detalle_fiado`

| Campo | Tipo | Reglas |
|---|---|---|
| `id_detalle` | SERIAL | PRIMARY KEY |
| `id_fiado` | INT | NOT NULL REFERENCES fiados(id_fiado) ON DELETE CASCADE |
| `id_producto` | INT | NOT NULL REFERENCES productos_servicios(id_producto) |
| `cantidad` | NUMERIC(10, 2) | NOT NULL CHECK (cantidad > 0) |
| `precio_unitario_credito` | NUMERIC(12, 2) | NOT NULL CHECK (precio_unitario_credito >= 0) |
| `subtotal` | NUMERIC(12, 2) | NOT NULL CHECK (subtotal >= 0) |

### `cronograma_pagos`

| Campo | Tipo | Reglas |
|---|---|---|
| `id_cuota` | SERIAL | PRIMARY KEY |
| `id_fiado` | INT | NOT NULL REFERENCES fiados(id_fiado) ON DELETE CASCADE |
| `numero_cuota` | INT | NOT NULL CHECK (numero_cuota >= 1) |
| `fecha_vencimiento` | DATE | NOT NULL |
| `saldo_inicial` | NUMERIC(12, 2) | NOT NULL |
| `cuota_fija` | NUMERIC(12, 2) | NOT NULL |
| `interes` | NUMERIC(12, 2) | NOT NULL |
| `amortizacion` | NUMERIC(12, 2) | NOT NULL |
| `saldo_final` | NUMERIC(12, 2) | NOT NULL |
| `estado` | VARCHAR(20) | NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'PAGADO', 'VENCIDO')) |
| `id_estado_cuenta` | INT | REFERENCES estados_cuenta(id_estado_cuenta) |

### `pagos`

| Campo | Tipo | Reglas |
|---|---|---|
| `id_pago` | SERIAL | PRIMARY KEY |
| `id_estado_cuenta` | INT | NOT NULL REFERENCES estados_cuenta(id_estado_cuenta) |
| `id_cuota` | INT | REFERENCES cronograma_pagos(id_cuota) |
| `fecha_pago` | TIMESTAMP | NOT NULL DEFAULT CURRENT_TIMESTAMP |
| `dias_mora` | INT | NOT NULL DEFAULT 0 |
| `monto_mora_pagado` | NUMERIC(12, 2) | NOT NULL DEFAULT 0.00 |
| `monto_interes_pagado` | NUMERIC(12, 2) | NOT NULL DEFAULT 0.00 |
| `monto_capital_pagado` | NUMERIC(12, 2) | NOT NULL DEFAULT 0.00 |
| `monto_total_pagado` | NUMERIC(12, 2) | NOT NULL |
| `metodo_pago` | VARCHAR(30) | NOT NULL |

## 3. Algoritmos

Las tasas usan año de 360 días y mes de 30. Los días entre fechas se cuentan con el calendario real. Las tasas no se redondean al calcular y se muestran con 7 decimales; el dinero se redondea a 2, hacia arriba en la mitad (HALF_UP).

| Cálculo | Fórmula |
|---|---|
| Tasa diaria desde tasa efectiva anual | TED = (1 + TEA)^(1/360) - 1 |
| Tasa diaria desde nominal anual con capitalización diaria | TED = TNA / 360 |
| Tasa mensual | TEM = (1 + TED)^30 - 1 |
| Interés de compra a fin de mes | I = P × [(1 + TED)^d - 1] |
| Capital después de la gracia | Pcap = P × (1 + TED)^dg |
| Cuota francesa | C = Pcap × TEM × (1 + TEM)^N / [(1 + TEM)^N - 1] |
| Mora | Imora = Sv × [(1 + TEDmora)^dmora - 1] |

1. **Ciclo:** si la compra ocurre hasta el día de corte, vence en el pago de ese mes. Si no, pasa al siguiente.
2. **Cuotas:** se suma el interés de gracia al capital, se calcula la cuota y la última se ajusta para dejar saldo 0.00.
3. **Estado de cuenta:** junta las compras a fin de mes y las cuotas que vencen en el mes.
4. **Pago:** solo se acepta el total exacto. Primero cubre mora, luego interés y al final capital.

## 4. Casos de prueba

Ver [CASOS_DE_PRUEBA.md](CASOS_DE_PRUEBA.md). Adjuntar capturas: **[COMPLETAR]**

## 5. Matriz de uso de IA

Esta matriz debe revisarse: el equipo declara lo que realmente hizo.

| Actividad | Herramienta | Qué se pidió | Qué se obtuvo | Cómo se revisó | Responsable |
|---|---|---|---|---|---|
| Estados de cuenta y pagos | Claude Code (Claude Opus 5.5) | Desarrollar la rama 6 del plan | Código y pruebas | Pruebas automáticas y por API. Revisión humana: **[COMPLETAR]** | **[COMPLETAR]** |
| Dashboard, portal y ayuda | Claude Code (Claude Opus 5.5) | Desarrollar la rama 7 del plan | Código y prueba | Pruebas automáticas y por API. Revisión humana: **[COMPLETAR]** | **[COMPLETAR]** |
| Documentación y SQL unido | Claude Code (Claude Opus 5.5) | Desarrollar la rama 8 del plan | Documentos y script SQL | SQL ejecutado en una base vacía. Revisión humana: **[COMPLETAR]** | **[COMPLETAR]** |
| Otras actividades | **[COMPLETAR]** | **[COMPLETAR]** | **[COMPLETAR]** | **[COMPLETAR]** | **[COMPLETAR]** |
