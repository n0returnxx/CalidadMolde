CREATE DATABASE IF NOT EXISTS calidad_molde_db;
USE calidad_molde_db;

CREATE TABLE proveedores (
                             rut_empresa VARCHAR(15) PRIMARY KEY,
                             nombre_marca VARCHAR(100) NOT NULL,
                             telefono VARCHAR(20) NOT NULL
);

CREATE TABLE lotes_pan (
                           id VARCHAR(20) PRIMARY KEY,
                           tipo_pan VARCHAR(20) NOT NULL,
                           cantidad_unidades INT NOT NULL,
                           precio_unitario INT NOT NULL,
                           contiene_lactosa BOOLEAN NOT NULL,
                           estado_lote VARCHAR(30) NOT NULL,
                           rut_proveedor VARCHAR(15) NOT NULL,
                           tipo_harina VARCHAR(30),
                           masa_madre BOOLEAN,
                           formato VARCHAR(30),
                           con_sesamo BOOLEAN,
                           gramaje_pieza INT,
                           tipo_corteza VARCHAR(30),
                           FOREIGN KEY (rut_proveedor) REFERENCES proveedores(rut_empresa)
);


INSERT INTO proveedores (rut_empresa, nombre_marca, telefono) VALUES
                                                                  ('76.123.456-7', 'Ideal S.A.', '+56 2 2345 6789'),
                                                                  ('77.987.654-3', 'Castaño', '+56 2 2987 6543'),
                                                                  ('78.456.789-0', 'Fuchs Panaderia Artesanal', '+56 9 8765 4321');