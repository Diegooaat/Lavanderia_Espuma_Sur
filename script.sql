CREATE DATABASE IF NOT EXISTS lavanderia_espuma_sur
    CHARACTER SET utf8mb4;

USE lavanderia_espuma_sur;

CREATE TABLE IF NOT EXISTS cliente (
                                       rut             VARCHAR(10) PRIMARY KEY,
    nombre_completo VARCHAR(80) NOT NULL,
    telefono        CHAR(9)     NOT NULL,
    CONSTRAINT chk_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
    );

-- Una sola tabla para los tres tipos de pedido.
-- Las columnas propias de otros tipos quedan en NULL.
CREATE TABLE IF NOT EXISTS pedido (
                                      codigo           CHAR(7)     PRIMARY KEY,
    rut_cliente      VARCHAR(10) NOT NULL,
    tipo             ENUM('ROPA', 'ROPA_DE_CAMA', 'ALFOMBRA') NOT NULL,
    descripcion      VARCHAR(40) NOT NULL,
    fecha_ingreso    DATE        NOT NULL,
    cantidad_piezas  INT         NOT NULL,
    estado           ENUM('RECIBIDO', 'EN_LAVADO', 'LISTO', 'ENTREGADO') NOT NULL DEFAULT 'RECIBIDO',

    -- Ropa
    peso_kilos       DECIMAL(4,2),
    tipo_lavado      ENUM('NORMAL', 'DELICADO', 'EN_SECO'),
    -- Ropa de cama
    plazas           INT,
    incluye_cobertor BOOLEAN,
    -- Alfombra
    metros_cuadrados DECIMAL(4,2),
    material         ENUM('LANA', 'SINTETICA', 'ALGODON'),

    CONSTRAINT fk_pedido_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT chk_codigo CHECK (codigo REGEXP '^LV-[0-9]{4}$'),
    CONSTRAINT chk_descripcion CHECK (CHAR_LENGTH(descripcion) BETWEEN 3 AND 40),
    CONSTRAINT chk_piezas CHECK (cantidad_piezas BETWEEN 1 AND 50),
    CONSTRAINT chk_peso CHECK (peso_kilos BETWEEN 1 AND 30),
    CONSTRAINT chk_plazas CHECK (plazas BETWEEN 1 AND 3),
    CONSTRAINT chk_metros CHECK (metros_cuadrados BETWEEN 1 AND 40),
    CONSTRAINT chk_datos_ropa CHECK (
                                        tipo <> 'ROPA' OR (peso_kilos IS NOT NULL AND tipo_lavado IS NOT NULL)),
    CONSTRAINT chk_datos_cama CHECK (
                                        tipo <> 'ROPA_DE_CAMA' OR (plazas IS NOT NULL AND incluye_cobertor IS NOT NULL)),
    CONSTRAINT chk_datos_alfombra CHECK (
                                            tipo <> 'ALFOMBRA' OR (metros_cuadrados IS NOT NULL AND material IS NOT NULL))
    );