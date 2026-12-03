-- FiadoControl: creación y datos iniciales. Ejecutar sobre una base PostgreSQL vacía.
-- Copia unida de backend/src/main/resources/db/schema.sql y data.sql.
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

-- ============================================================================
-- FiadoControl (SI642) - Datos Semilla Iniciales
-- Contraseña por defecto de usuarios demo: 123456
-- ============================================================================

INSERT INTO usuarios (id_usuario, username, email, password_hash, rol, estado_activo, nombres, apellidos, telefono)
VALUES
    (1, 'admin', 'admin@fiadocontrol.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ADMIN_SISTEMA', TRUE, 'Ayrton', 'Administrador', '999000111'),
    (2, 'bodega_pepe', 'tienda@fiadocontrol.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ADMIN_TIENDA', TRUE, 'José', 'Quispe Mamani', '987654321'),
    (3, 'cliente_juan', 'juan.perez@correo.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'CLIENTE', TRUE, 'Juan', 'Pérez García', '987111222'),
    (4, 'cliente_maria', 'maria.lopez@correo.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'CLIENTE', TRUE, 'María', 'López Torres', '912345678'),
    (5, 'cliente_carlos', 'carlos.ramirez@correo.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'CLIENTE', TRUE, 'Carlos', 'Ramírez Díaz', '999888777')
ON CONFLICT (id_usuario) DO NOTHING;

INSERT INTO tiendas (id_tienda, id_usuario_admin, nombre_comercial, giro_negocio, ruc_comerciante, dni_comerciante, direccion, telefono, estado_activo)
VALUES
    (1, 2, 'Bodega Don Pepe', 'Abarrotes y Bebidas', '20123456789', '45678912', 'Av. Los Próceres 450, Lima', '987654321', TRUE)
ON CONFLICT (id_tienda) DO NOTHING;

INSERT INTO productos_servicios (id_producto, id_tienda, codigo, nombre, descripcion, marca, proveedor, unidad_medida, imagen_url, precio_contado, precio_credito, permite_fin_mes, permite_cuotas, estado_activo)
VALUES
    (1, 1, 'PROD-001', 'Saco de Arroz Extra 50kg', 'Arroz superior de grano largo en saco de 50 kg', 'Costeño', 'Distribuidora Central', 'Saco', 'https://placehold.co/120x120?text=Arroz', 170.00, 180.00, TRUE, TRUE, TRUE),
    (2, 1, 'PROD-002', 'Aceite Vegetal 1L (Caja x12)', 'Caja de 12 botellas de aceite vegetal de 1 litro', 'Primor', 'Alicorp', 'Caja', 'https://placehold.co/120x120?text=Aceite', 95.00, 100.00, TRUE, TRUE, TRUE),
    (3, 1, 'PROD-003', 'Canasta Básica Familiar', 'Pack de abarrotes esenciales mensuales', 'Bodega Don Pepe', 'Propio', 'Pack', 'https://placehold.co/120x120?text=Canasta', 280.00, 300.00, TRUE, TRUE, TRUE),
    (4, 1, 'PROD-004', 'Balón de Gas Doméstico 10kg', 'Recarga de balón de gas GLP 10 kg', 'Solgas', 'Solgas Perú', 'Unidad', 'https://placehold.co/120x120?text=Gas', 48.00, 50.00, TRUE, FALSE, TRUE),
    (5, 1, 'SERV-001', 'Mantenimiento Eléctrico Doméstico', 'Servicio técnico de revisión de tablero y cableado', 'Servicio Pro', 'Técnicos Asociados', 'Servicio', 'https://placehold.co/120x120?text=Servicio', 110.00, 120.00, FALSE, TRUE, TRUE)
ON CONFLICT (id_tienda, codigo) DO NOTHING;

-- Clientes alineados a los 3 Juegos de Datos de Prueba (marco_conceptual_y_datos_de_prueba.md)
INSERT INTO clientes (
    id_cliente, id_usuario, id_tienda, nombres, apellidos, dni, direccion, telefono,
    moneda, limite_credito, saldo_utilizado, max_meses,
    tipo_tasa, periodo_tasa, capitalizacion_dias, tasa_compensatoria,
    tasa_moratoria, tipo_tasa_mora, periodo_tasa_mora, capitalizacion_dias_mora,
    dia_corte, dia_pago, estado_activo
)
VALUES
    -- Juego 1: TNA 24% diaria (m=360), corte 20, pago 26
    (1, 3, 1, 'Juan', 'Pérez García', '11111111', 'Jr. Las Flores 123, Lima', '987111222',
     'PEN', 2000.00, 0.00, 12,
     'NOMINAL', 'ANUAL', 1, 0.24000000,
     0.12000000, 'NOMINAL', 'ANUAL', 1,
     20, 26, TRUE),
    -- Juego 2: TNA 24% diaria (m=360), corte 20, pago 26
    (2, 4, 1, 'María', 'López Torres', '22222222', 'Av. Universitaria 890, Lima', '912345678',
     'PEN', 2500.00, 0.00, 12,
     'NOMINAL', 'ANUAL', 1, 0.24000000,
     0.12000000, 'NOMINAL', 'ANUAL', 1,
     20, 26, TRUE),
    -- Juego 3: TEA 30% compensatoria, TNA 12% moratoria diaria, corte 20, pago 26
    (3, 5, 1, 'Carlos', 'Ramírez Díaz', '33333333', 'Calle Los Olivos 321, Lima', '999888777',
     'PEN', 1500.00, 0.00, 6,
     'EFECTIVA', 'ANUAL', 1, 0.30000000,
     0.12000000, 'NOMINAL', 'ANUAL', 1,
     20, 26, TRUE)
ON CONFLICT (id_tienda, dni) DO NOTHING;

-- Sincronizar secuencias SERIAL
SELECT setval('usuarios_id_usuario_seq', COALESCE((SELECT MAX(id_usuario) FROM usuarios), 1));
SELECT setval('tiendas_id_tienda_seq', COALESCE((SELECT MAX(id_tienda) FROM tiendas), 1));
SELECT setval('productos_servicios_id_producto_seq', COALESCE((SELECT MAX(id_producto) FROM productos_servicios), 1));
SELECT setval('clientes_id_cliente_seq', COALESCE((SELECT MAX(id_cliente) FROM clientes), 1));
SELECT setval('estados_cuenta_id_estado_cuenta_seq', COALESCE((SELECT MAX(id_estado_cuenta) FROM estados_cuenta), 1));
SELECT setval('fiados_id_fiado_seq', COALESCE((SELECT MAX(id_fiado) FROM fiados), 1));
SELECT setval('detalle_fiado_id_detalle_seq', COALESCE((SELECT MAX(id_detalle) FROM detalle_fiado), 1));
SELECT setval('cronograma_pagos_id_cuota_seq', COALESCE((SELECT MAX(id_cuota) FROM cronograma_pagos), 1));
SELECT setval('pagos_id_pago_seq', COALESCE((SELECT MAX(id_pago) FROM pagos), 1));

-- Casos del Excel validador.
-- Si el cliente ya existe no se toca nada. Van después de setval porque usan ids automáticos.
-- El hash '!' no es una contraseña válida: con estas cuentas no se puede iniciar sesión.

-- Prueba 1: pago único con mora
WITH u AS (
    INSERT INTO usuarios (username, email, password_hash, rol, nombres, apellidos, telefono)
    SELECT 'cli_99000001_1', 'cliente_99000001_1@fiadocontrol.com', '!', 'CLIENTE', 'Excel', 'Prueba Uno', '900000000'
    WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE id_tienda = 1 AND dni = '99000001')
    ON CONFLICT DO NOTHING
    RETURNING id_usuario
), c AS (
    INSERT INTO clientes (id_usuario, id_tienda, nombres, apellidos, dni, direccion, telefono, limite_credito, saldo_utilizado,
        max_meses, tipo_tasa, periodo_tasa, tasa_compensatoria, tasa_moratoria, dia_corte, dia_pago)
    SELECT id_usuario, 1, 'Excel', 'Prueba Uno', '99000001', 'Cliente ficticio de demostracion', '900000000', 500.00, 500.00,
        1, 'NOMINAL', 'ANUAL', 0.24, 0.36, 20, 26
    FROM u
    RETURNING id_cliente
), e AS (
    INSERT INTO estados_cuenta (id_cliente, id_tienda, periodo_mes, periodo_anio, fecha_corte, fecha_pago_pactada,
        total_capital, total_interes_compensatorio, monto_total_exigible)
    SELECT id_cliente, 1, 9, 2026, DATE '2026-09-20', DATE '2026-09-26', 500.00, 7.05, 507.05
    FROM c
    RETURNING id_estado_cuenta, id_cliente
)
INSERT INTO fiados (id_cliente, id_tienda, fecha_hora_compra, modalidad_pago, plazo_meses, monto_principal, dias_gracia_total,
    monto_capitalizado, tasa_compensatoria_aplicada, id_estado_cuenta, fecha_pago_ciclo, ted_aplicada)
SELECT id_cliente, 1, TIMESTAMP '2026-09-05 12:00:00', 'FIN_MES', 1, 500.00, 21,
    500.00, 0.24, id_estado_cuenta, DATE '2026-09-26', 0.000666666666667
FROM e;

-- Prueba 2: cuotas con gracia, método francés
WITH u AS (
    INSERT INTO usuarios (username, email, password_hash, rol, nombres, apellidos, telefono)
    SELECT 'cli_99000002_1', 'cliente_99000002_1@fiadocontrol.com', '!', 'CLIENTE', 'Excel', 'Prueba Dos', '900000000'
    WHERE NOT EXISTS (SELECT 1 FROM clientes WHERE id_tienda = 1 AND dni = '99000002')
    ON CONFLICT DO NOTHING
    RETURNING id_usuario
), c AS (
    INSERT INTO clientes (id_usuario, id_tienda, nombres, apellidos, dni, direccion, telefono, limite_credito, saldo_utilizado,
        max_meses, tipo_tasa, periodo_tasa, tasa_compensatoria, tasa_moratoria, dia_corte, dia_pago)
    SELECT id_usuario, 1, 'Excel', 'Prueba Dos', '99000002', 'Cliente ficticio de demostracion', '900000000', 900.00, 900.00,
        3, 'EFECTIVA', 'ANUAL', 0.30, 0.00, 20, 26
    FROM u
    RETURNING id_cliente
), f AS (
    INSERT INTO fiados (id_cliente, id_tienda, fecha_hora_compra, modalidad_pago, plazo_meses, monto_principal, dias_gracia_total,
        monto_capitalizado, tasa_compensatoria_aplicada, fecha_pago_ciclo, ted_aplicada)
    SELECT id_cliente, 1, TIMESTAMP '2026-09-15 12:00:00', 'CUOTAS_FRANCES', 3, 900.00, 11,
        907.24, 0.30, DATE '2026-09-26', 0.000729055255204
    FROM c
    RETURNING id_fiado
)
INSERT INTO cronograma_pagos (id_fiado, numero_cuota, fecha_vencimiento, saldo_inicial, cuota_fija, interes, amortizacion, saldo_final)
SELECT f.id_fiado, q.*
FROM f CROSS JOIN (VALUES
    (1, DATE '2026-10-26', 907.24, 315.88, 20.05, 295.83, 611.41),
    (2, DATE '2026-11-26', 611.41, 315.88, 13.51, 302.37, 309.04),
    (3, DATE '2026-12-26', 309.04, 315.87, 6.83, 309.04, 0.00)
) AS q;
