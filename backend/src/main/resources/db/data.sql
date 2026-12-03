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
