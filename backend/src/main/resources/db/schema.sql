-- ============================================================================
-- FiadoControl (SI642) - Esquema Relacional PostgreSQL
-- Alineado a Entidad-relacion-mejorado.erd y Plan de Desarrollo (Sección 7)
-- ============================================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL CHECK (rol IN ('ADMIN_SISTEMA', 'ADMIN_TIENDA', 'CLIENTE')),
    estado_activo BOOLEAN NOT NULL DEFAULT TRUE,
    fecha_creacion TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    nombres VARCHAR(80),
    apellidos VARCHAR(80),
    telefono VARCHAR(15)
);

CREATE TABLE IF NOT EXISTS tiendas (
    id_tienda SERIAL PRIMARY KEY,
    id_usuario_admin INT NOT NULL UNIQUE REFERENCES usuarios(id_usuario),
    nombre_comercial VARCHAR(120) NOT NULL,
    giro_negocio VARCHAR(60) NOT NULL,
    ruc_comerciante CHAR(11) NOT NULL UNIQUE,
    dni_comerciante CHAR(8) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    estado_activo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS productos_servicios (
    id_producto SERIAL PRIMARY KEY,
    id_tienda INT NOT NULL REFERENCES tiendas(id_tienda),
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT,
    marca VARCHAR(60),
    proveedor VARCHAR(100),
    unidad_medida VARCHAR(30) NOT NULL,
    imagen_url TEXT,
    precio_contado NUMERIC(12, 2) NOT NULL CHECK (precio_contado >= 0),
    precio_credito NUMERIC(12, 2) NOT NULL CHECK (precio_credito >= 0),
    permite_fin_mes BOOLEAN NOT NULL DEFAULT TRUE,
    permite_cuotas BOOLEAN NOT NULL DEFAULT TRUE,
    estado_activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_producto_codigo_tienda UNIQUE (id_tienda, codigo)
);

CREATE TABLE IF NOT EXISTS clientes (
    id_cliente SERIAL PRIMARY KEY,
    id_usuario INT NOT NULL REFERENCES usuarios(id_usuario),
    id_tienda INT NOT NULL REFERENCES tiendas(id_tienda),
    nombres VARCHAR(80) NOT NULL,
    apellidos VARCHAR(80) NOT NULL,
    dni CHAR(8) NOT NULL,
    direccion VARCHAR(200) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    moneda CHAR(3) NOT NULL DEFAULT 'PEN' CHECK (moneda IN ('PEN', 'USD')),
    limite_credito NUMERIC(12, 2) NOT NULL CHECK (limite_credito > 0),
    saldo_utilizado NUMERIC(12, 2) NOT NULL DEFAULT 0.00 CHECK (saldo_utilizado >= 0),
    max_meses INT NOT NULL DEFAULT 12 CHECK (max_meses >= 1),
    tipo_tasa VARCHAR(10) NOT NULL CHECK (tipo_tasa IN ('NOMINAL', 'EFECTIVA')),
    periodo_tasa VARCHAR(10) NOT NULL CHECK (periodo_tasa IN ('ANUAL', 'MENSUAL')),
    capitalizacion_dias INT NOT NULL DEFAULT 1,
    tasa_compensatoria NUMERIC(14, 8) NOT NULL CHECK (tasa_compensatoria >= 0),
    tasa_moratoria NUMERIC(14, 8) NOT NULL CHECK (tasa_moratoria >= 0),
    tipo_tasa_mora VARCHAR(10) NOT NULL DEFAULT 'NOMINAL' CHECK (tipo_tasa_mora IN ('NOMINAL', 'EFECTIVA')),
    periodo_tasa_mora VARCHAR(10) NOT NULL DEFAULT 'ANUAL' CHECK (periodo_tasa_mora IN ('ANUAL', 'MENSUAL')),
    capitalizacion_dias_mora INT NOT NULL DEFAULT 1,
    dia_corte INT NOT NULL CHECK (dia_corte BETWEEN 1 AND 30),
    dia_pago INT NOT NULL CHECK (dia_pago BETWEEN 1 AND 30),
    estado_activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uq_cliente_dni_tienda UNIQUE (id_tienda, dni)
);
-- Un usuario puede ser cliente de varias tiendas (una vez en cada una)
ALTER TABLE clientes DROP CONSTRAINT IF EXISTS clientes_id_usuario_key;
CREATE UNIQUE INDEX IF NOT EXISTS uq_cliente_usuario_tienda ON clientes (id_usuario, id_tienda);

CREATE TABLE IF NOT EXISTS estados_cuenta (
    id_estado_cuenta SERIAL PRIMARY KEY,
    id_cliente INT NOT NULL REFERENCES clientes(id_cliente),
    id_tienda INT NOT NULL REFERENCES tiendas(id_tienda),
    periodo_mes INT NOT NULL CHECK (periodo_mes BETWEEN 1 AND 12),
    periodo_anio INT NOT NULL CHECK (periodo_anio >= 2020),
    fecha_corte DATE NOT NULL,
    fecha_pago_pactada DATE NOT NULL,
    total_capital NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    total_interes_compensatorio NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    total_interes_moratorio NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    monto_total_exigible NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    estado VARCHAR(20) NOT NULL DEFAULT 'EMITIDO' CHECK (estado IN ('EMITIDO', 'PAGADO', 'VENCIDO')),
    CONSTRAINT uq_estado_cuenta_periodo UNIQUE (id_cliente, periodo_mes, periodo_anio)
);

CREATE TABLE IF NOT EXISTS fiados (
    id_fiado SERIAL PRIMARY KEY,
    id_cliente INT NOT NULL REFERENCES clientes(id_cliente),
    id_tienda INT NOT NULL REFERENCES tiendas(id_tienda),
    fecha_hora_compra TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    modalidad_pago VARCHAR(20) NOT NULL CHECK (modalidad_pago IN ('FIN_MES', 'CUOTAS_FRANCES')),
    plazo_meses INT NOT NULL DEFAULT 1 CHECK (plazo_meses >= 1),
    monto_principal NUMERIC(12, 2) NOT NULL CHECK (monto_principal > 0),
    dias_gracia_total INT NOT NULL DEFAULT 0,
    monto_capitalizado NUMERIC(12, 2) NOT NULL,
    tasa_compensatoria_aplicada NUMERIC(14, 8) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO' CHECK (estado IN ('ACTIVO', 'PAGADO', 'VENCIDO')),
    id_estado_cuenta INT REFERENCES estados_cuenta(id_estado_cuenta),
    fecha_pago_ciclo DATE NOT NULL
);

CREATE TABLE IF NOT EXISTS detalle_fiado (
    id_detalle SERIAL PRIMARY KEY,
    id_fiado INT NOT NULL REFERENCES fiados(id_fiado) ON DELETE CASCADE,
    id_producto INT NOT NULL REFERENCES productos_servicios(id_producto),
    cantidad NUMERIC(10, 2) NOT NULL CHECK (cantidad > 0),
    precio_unitario_credito NUMERIC(12, 2) NOT NULL CHECK (precio_unitario_credito >= 0),
    subtotal NUMERIC(12, 2) NOT NULL CHECK (subtotal >= 0)
);

CREATE TABLE IF NOT EXISTS cronograma_pagos (
    id_cuota SERIAL PRIMARY KEY,
    id_fiado INT NOT NULL REFERENCES fiados(id_fiado) ON DELETE CASCADE,
    numero_cuota INT NOT NULL CHECK (numero_cuota >= 1),
    fecha_vencimiento DATE NOT NULL,
    saldo_inicial NUMERIC(12, 2) NOT NULL,
    cuota_fija NUMERIC(12, 2) NOT NULL,
    interes NUMERIC(12, 2) NOT NULL,
    amortizacion NUMERIC(12, 2) NOT NULL,
    saldo_final NUMERIC(12, 2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE' CHECK (estado IN ('PENDIENTE', 'PAGADO', 'VENCIDO')),
    id_estado_cuenta INT REFERENCES estados_cuenta(id_estado_cuenta)
);

CREATE TABLE IF NOT EXISTS pagos (
    id_pago SERIAL PRIMARY KEY,
    id_estado_cuenta INT NOT NULL REFERENCES estados_cuenta(id_estado_cuenta),
    id_cuota INT REFERENCES cronograma_pagos(id_cuota),
    fecha_pago TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    dias_mora INT NOT NULL DEFAULT 0,
    monto_mora_pagado NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    monto_interes_pagado NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    monto_capital_pagado NUMERIC(12, 2) NOT NULL DEFAULT 0.00,
    monto_total_pagado NUMERIC(12, 2) NOT NULL,
    metodo_pago VARCHAR(30) NOT NULL
);

ALTER TABLE fiados ADD COLUMN IF NOT EXISTS ted_aplicada NUMERIC(20, 15);
ALTER TABLE fiados ALTER COLUMN ted_aplicada TYPE NUMERIC(20, 15);

CREATE INDEX IF NOT EXISTS idx_productos_tienda ON productos_servicios(id_tienda);
CREATE INDEX IF NOT EXISTS idx_clientes_tienda ON clientes(id_tienda);
CREATE INDEX IF NOT EXISTS idx_fiados_cliente ON fiados(id_cliente);
CREATE INDEX IF NOT EXISTS idx_fiados_estado_cuenta ON fiados(id_estado_cuenta);
CREATE INDEX IF NOT EXISTS idx_cronograma_fiado ON cronograma_pagos(id_fiado);
CREATE INDEX IF NOT EXISTS idx_cronograma_estado_cuenta ON cronograma_pagos(id_estado_cuenta);
CREATE INDEX IF NOT EXISTS idx_estados_cuenta_cliente ON estados_cuenta(id_cliente);

CREATE INDEX IF NOT EXISTS idx_pagos_estado_cuenta ON pagos(id_estado_cuenta);
