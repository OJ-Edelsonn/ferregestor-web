CREATE DATABASE IF NOT EXISTS bd_ferreteria
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE bd_ferreteria;

CREATE TABLE IF NOT EXISTS categoria (
    id_categoria INT AUTO_INCREMENT,
    nombre_categoria VARCHAR(100) NOT NULL,
    descripcion VARCHAR(255),
    CONSTRAINT pk_categoria PRIMARY KEY (id_categoria),
    CONSTRAINT uk_categoria_nombre UNIQUE (nombre_categoria)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS proveedor (
    id_proveedor INT AUTO_INCREMENT,
    razon_social VARCHAR(150) NOT NULL,
    ruc VARCHAR(11) NOT NULL,
    telefono VARCHAR(20),
    direccion VARCHAR(200),
    correo VARCHAR(120),
    CONSTRAINT pk_proveedor PRIMARY KEY (id_proveedor),
    CONSTRAINT uk_proveedor_ruc UNIQUE (ruc),
    CONSTRAINT chk_proveedor_ruc CHECK (CHAR_LENGTH(ruc) = 11)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS producto (
    id_producto INT AUTO_INCREMENT,
    nombre_producto VARCHAR(150) NOT NULL,
    descripcion VARCHAR(255),
    precio_compra DECIMAL(10,2) NOT NULL,
    precio_venta DECIMAL(10,2) NOT NULL,
    stock INT NOT NULL DEFAULT 0,
    stock_minimo INT NOT NULL DEFAULT 0,
    id_categoria INT NOT NULL,
    id_proveedor INT NOT NULL,
    CONSTRAINT pk_producto PRIMARY KEY (id_producto),
    CONSTRAINT fk_producto_categoria FOREIGN KEY (id_categoria)
        REFERENCES categoria (id_categoria)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_producto_proveedor FOREIGN KEY (id_proveedor)
        REFERENCES proveedor (id_proveedor)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_producto_precio_compra CHECK (precio_compra >= 0),
    CONSTRAINT chk_producto_precio_venta CHECK (precio_venta >= 0),
    CONSTRAINT chk_producto_stock CHECK (stock >= 0),
    CONSTRAINT chk_producto_stock_minimo CHECK (stock_minimo >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS cliente (
    id_cliente INT AUTO_INCREMENT,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni_ruc VARCHAR(11) NOT NULL,
    telefono VARCHAR(20),
    direccion VARCHAR(200),
    correo VARCHAR(120),
    CONSTRAINT pk_cliente PRIMARY KEY (id_cliente),
    CONSTRAINT uk_cliente_dni_ruc UNIQUE (dni_ruc),
    CONSTRAINT chk_cliente_dni_ruc CHECK (CHAR_LENGTH(dni_ruc) BETWEEN 8 AND 11)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS venta (
    id_venta INT AUTO_INCREMENT,
    fecha_venta DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_cliente INT NOT NULL,
    total DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    CONSTRAINT pk_venta PRIMARY KEY (id_venta),
    CONSTRAINT fk_venta_cliente FOREIGN KEY (id_cliente)
        REFERENCES cliente (id_cliente)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_venta_total CHECK (total >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalle_venta (
    id_detalle INT AUTO_INCREMENT,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    CONSTRAINT pk_detalle_venta PRIMARY KEY (id_detalle),
    CONSTRAINT fk_detalle_venta FOREIGN KEY (id_venta)
        REFERENCES venta (id_venta)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto FOREIGN KEY (id_producto)
        REFERENCES producto (id_producto)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_detalle_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_detalle_precio_unitario CHECK (precio_unitario >= 0),
    CONSTRAINT chk_detalle_subtotal CHECK (subtotal >= 0)
) ENGINE=InnoDB;

CREATE INDEX idx_producto_nombre ON producto (nombre_producto);
CREATE INDEX idx_producto_categoria ON producto (id_categoria);
CREATE INDEX idx_cliente_nombre ON cliente (nombres, apellidos);
CREATE INDEX idx_venta_fecha ON venta (fecha_venta);

INSERT INTO categoria (nombre_categoria, descripcion) VALUES
('Construccion', 'Materiales para obras y acabados basicos'),
('Herramientas', 'Herramientas manuales y electricas'),
('Pinturas', 'Pinturas, brochas y accesorios'),
('Electricidad', 'Cables, interruptores y accesorios electricos'),
('Gasfiteria', 'Tubos, conexiones y accesorios sanitarios');

INSERT INTO proveedor (razon_social, ruc, telefono, direccion, correo) VALUES
('Distribuidora San Martin SAC', '20123456789', '987654321', 'Av. Industrial 125, Lima', 'ventas@sanmartin.com'),
('Herramientas del Norte EIRL', '20456789123', '956123478', 'Jr. Los Talleres 450, Lima', 'contacto@herramientasnorte.com'),
('Pinturas Andinas SAC', '20555111222', '944555666', 'Av. Los Colores 315, Lima', 'pedidos@pinturasandinas.com'),
('Electro Ferretera SAC', '20666777888', '933222111', 'Av. Electricistas 220, Lima', 'ventas@electroferretera.com'),
('Tubos y Conexiones Peru SAC', '20777888999', '922111333', 'Calle Los Plomeros 789, Lima', 'atencion@tubosyconexiones.com');

INSERT INTO producto (nombre_producto, descripcion, precio_compra, precio_venta, stock, stock_minimo, id_categoria, id_proveedor) VALUES
('Cemento Portland Tipo I 42.5 kg', 'Bolsa de cemento para construccion general', 25.00, 32.50, 48, 10, 1, 1),
('Ladrillo King Kong', 'Ladrillo de arcilla para muros', 0.75, 1.10, 900, 200, 1, 1),
('Martillo de carpintero', 'Martillo con mango de fibra', 18.00, 27.90, 24, 5, 2, 2),
('Taladro percutor 650W', 'Taladro electrico para uso domestico', 105.00, 145.00, 3, 3, 2, 2),
('Pintura latex blanco 1 galon', 'Pintura latex lavable color blanco', 27.50, 38.00, 18, 5, 3, 3),
('Brocha 2 pulgadas', 'Brocha para pintura general', 2.80, 4.50, 30, 8, 3, 3),
('Cable THW 12 AWG por metro', 'Cable electrico flexible calibre 12', 0.45, 0.70, 120, 50, 4, 4),
('Interruptor simple', 'Interruptor de pared color blanco', 5.00, 8.50, 40, 15, 4, 4),
('Tubo PVC 1/2 pulgada', 'Tubo PVC para agua fria', 1.40, 2.20, 60, 20, 5, 5),
('Llave francesa 10 pulgadas', 'Llave ajustable de acero', 22.00, 35.00, 4, 4, 2, 2);

INSERT INTO cliente (nombres, apellidos, dni_ruc, telefono, direccion, correo) VALUES
('Juan Carlos', 'Perez Rojas', '45678912', '987111222', 'Av. Peru 145, Lima', 'juan.perez@email.com'),
('Maria Elena', 'Torres Diaz', '45889977', '987333444', 'Jr. Amazonas 330, Lima', 'maria.torres@email.com'),
('Constructora Alfa SAC', 'Cliente Empresa', '20600111222', '955666777', 'Av. Las Obras 900, Lima', 'compras@constructoraalfa.com'),
('Luis Alberto', 'Gomez Ruiz', '41234567', '966777888', 'Calle Los Cedros 210, Lima', 'luis.gomez@email.com'),
('Rosa Maria', 'Quispe Flores', '42345678', '944111555', 'Pasaje Los Pinos 80, Lima', 'rosa.quispe@email.com');

INSERT INTO venta (fecha_venta, id_cliente, total) VALUES
('2026-06-01 09:30:00', 1, 37.00),
('2026-06-02 15:45:00', 2, 176.00),
('2026-06-03 11:15:00', 3, 98.00);

INSERT INTO detalle_venta (id_venta, id_producto, cantidad, precio_unitario, subtotal) VALUES
(1, 1, 1, 32.50, 32.50),
(1, 6, 1, 4.50, 4.50),
(2, 4, 1, 145.00, 145.00),
(2, 8, 2, 8.50, 17.00),
(2, 7, 20, 0.70, 14.00),
(3, 5, 2, 38.00, 76.00),
(3, 9, 10, 2.20, 22.00);

UPDATE producto p
INNER JOIN (
    SELECT id_producto, SUM(cantidad) AS cantidad_vendida
    FROM detalle_venta
    GROUP BY id_producto
) dv ON p.id_producto = dv.id_producto
SET p.stock = p.stock - dv.cantidad_vendida;
