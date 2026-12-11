CREATE DATABASE IF NOT EXISTS limpio_express CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE limpio_express;

CREATE TABLE cliente (
                         rut VARCHAR(12) PRIMARY KEY,
                         nombre_completo VARCHAR(100) NOT NULL,
                         telefono CHAR(9) NOT NULL
);

CREATE TABLE lavado (
                        codigo VARCHAR(7) PRIMARY KEY,
                        rut_cliente VARCHAR(12) NOT NULL,
                        tipo_lavado ENUM('POR_KILO', 'EN_SECO') NOT NULL,
                        fecha_ingreso DATE NOT NULL,
                        urgente BOOLEAN NOT NULL DEFAULT FALSE,
                        estado ENUM('RECIBIDO', 'LAVANDO', 'LISTO', 'ENTREGADO') NOT NULL DEFAULT 'RECIBIDO',
                        peso_kg DECIMAL(4,1) NULL,
                        tipo_secado VARCHAR(20) NULL,
                        cantidad_prendas INT NULL,
                        tipo_prenda VARCHAR(20) NULL,
                        costo_total INT NOT NULL,
                        CONSTRAINT fk_lavado_cliente FOREIGN KEY (rut_cliente)
                            REFERENCES cliente(rut) ON UPDATE CASCADE ON DELETE RESTRICT
);

-- Datos ficticios iniciales (C8)
INSERT INTO cliente VALUES ('12345678-9', 'Camila Rojas', '987654321');
INSERT INTO cliente VALUES ('9876543-2', 'Matías Soto', '912345678');

INSERT INTO lavado (codigo, rut_cliente, tipo_lavado, fecha_ingreso, urgente, estado, peso_kg, tipo_secado, costo_total)
VALUES ('LAV-001', '12345678-9', 'POR_KILO', CURDATE(), TRUE, 'RECIBIDO', 5.0, 'Máquina', 14500);

INSERT INTO lavado (codigo, rut_cliente, tipo_lavado, fecha_ingreso, urgente, estado, cantidad_prendas, tipo_prenda, costo_total)
VALUES ('LAV-125', '9876543-2', 'EN_SECO', CURDATE(), FALSE, 'LAVANDO', 2, 'Abrigo', 12000);