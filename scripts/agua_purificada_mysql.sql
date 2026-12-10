-- =====================================================================
-- AquaControl - Base de datos MySQL (XAMPP / MySQL 8)
-- Crea la BD desde cero con sus 3 tablas y datos de prueba ficticios.
-- OJO: borra la BD anterior si existe.
-- =====================================================================

DROP DATABASE IF EXISTS agua_purificada;
CREATE DATABASE agua_purificada CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE agua_purificada;

-- Entidad relacionada: un cliente tiene muchos pedidos (1 : N)
CREATE TABLE cliente (
    id         INT          NOT NULL AUTO_INCREMENT,
    nombre     VARCHAR(100) NOT NULL,
    rut        VARCHAR(12)  NOT NULL,
    telefono   CHAR(9)      NOT NULL,
    direccion  VARCHAR(160) NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (id),
    CONSTRAINT uq_cliente_rut UNIQUE (rut)
);

-- Elemento principal. Una sola tabla para los dos tipos:
-- litros y material solo se usan en BIDON; tamano y funcion solo en DISPENSADOR.
CREATE TABLE pedido (
    id          INT          NOT NULL AUTO_INCREMENT,
    codigo      CHAR(7)      NOT NULL,
    tipo        VARCHAR(12)  NOT NULL,
    id_cliente  INT          NOT NULL,
    cantidad    INT          NOT NULL,
    estado      VARCHAR(20)  NOT NULL DEFAULT 'Recibido',
    litros      INT          NULL,
    material    VARCHAR(15)  NULL,
    tamano      VARCHAR(10)  NULL,
    funcion     VARCHAR(12)  NULL,
    CONSTRAINT pk_pedido PRIMARY KEY (id),
    CONSTRAINT uq_pedido_codigo UNIQUE (codigo),
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id),
    CONSTRAINT ck_pedido_tipo CHECK (tipo IN ('BIDON', 'DISPENSADOR')),
    CONSTRAINT ck_pedido_cantidad CHECK (cantidad BETWEEN 1 AND 20),
    CONSTRAINT ck_pedido_estado CHECK (estado IN ('Recibido', 'En preparación', 'En ruta', 'Entregado'))
);

-- Inventario de la bodega (módulo extra)
CREATE TABLE stock (
    id              INT          NOT NULL AUTO_INCREMENT,
    producto        VARCHAR(100) NOT NULL,
    cantidad        INT          NOT NULL DEFAULT 0,
    precio_unitario INT          NOT NULL DEFAULT 0,
    CONSTRAINT pk_stock PRIMARY KEY (id),
    CONSTRAINT uq_stock_producto UNIQUE (producto),
    CONSTRAINT ck_stock_cantidad CHECK (cantidad >= 0)
);

-- ---------------------------------------------------------------- datos de prueba (ficticios)
INSERT INTO cliente (nombre, rut, telefono, direccion) VALUES
('Juana Pérez Soto',   '11111111-1', '911111111', 'Los Aromos 123'),
('Pedro Rojas Díaz',   '22222222-2', '922222222', 'Av. Central 456'),
('Oficina Andes Ltda', '76543210-K', '933333333', 'Calle Norte 789');

INSERT INTO pedido (codigo, tipo, id_cliente, cantidad, estado, litros, material, tamano, funcion) VALUES
('BD-0001', 'BIDON',       1, 4, 'Recibido',       20, 'Policarbonato', NULL, NULL),
('BD-0002', 'BIDON',       2, 2, 'En ruta',        10, 'PET',           NULL, NULL),
('DP-0001', 'DISPENSADOR', 3, 1, 'En preparación', NULL, NULL, 'Grande', 'Frío/Calor');

INSERT INTO stock (producto, cantidad, precio_unitario) VALUES
('Dispensador pequeño', 5, 7000),
('Dispensador grande', 3, 10000),
('Máquina frío/calor', 2, 70000),
('Bidón de 20 litros', 40, 4000),
('Bidón de 10 litros', 25, 2500);
