-- Script SQL de referencia para MySQL (GamerZone - DSY1104)
CREATE DATABASE IF NOT EXISTS gamerzone_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gamerzone_db;

CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  rut VARCHAR(20) NOT NULL,
  nombre VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL,
  password VARCHAR(255) NOT NULL,
  direccion VARCHAR(255),
  region VARCHAR(120),
  provincia VARCHAR(120),
  comuna VARCHAR(120),
  bloqueado BOOLEAN NOT NULL DEFAULT FALSE,
  rol VARCHAR(20) NOT NULL DEFAULT 'USUARIO',
  es_admin_principal BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT uk_usuarios_email UNIQUE (email)
);

CREATE TABLE IF NOT EXISTS productos (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(30) NOT NULL,
  titulo VARCHAR(180) NOT NULL,
  categoria VARCHAR(100) NOT NULL,
  plataforma VARCHAR(120) NOT NULL,
  precio INT NOT NULL,
  stock INT NOT NULL,
  imagen VARCHAR(600) NOT NULL,
  descripcion TEXT NOT NULL,
  CONSTRAINT uk_productos_codigo UNIQUE (codigo)
);

CREATE TABLE IF NOT EXISTS boletas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  num_boleta BIGINT NOT NULL,
  fecha_emision DATETIME NOT NULL,
  estado VARCHAR(20) NOT NULL DEFAULT 'EMITIDA',
  usuario_id BIGINT,
  cliente_nombre VARCHAR(120) NOT NULL,
  cliente_email VARCHAR(160) NOT NULL,
  cliente_rut VARCHAR(20) NOT NULL,
  direccion_entrega VARCHAR(255),
  region_entrega VARCHAR(120),
  provincia_entrega VARCHAR(120),
  comuna_entrega VARCHAR(120),
  monto_neto INT NOT NULL,
  monto_iva INT NOT NULL,
  total INT NOT NULL,
  fecha_devolucion DATETIME,
  CONSTRAINT uk_boletas_num_boleta UNIQUE (num_boleta),
  CONSTRAINT fk_boletas_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS detalle_boletas (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  boleta_id BIGINT NOT NULL,
  producto_id BIGINT,
  codigo_producto VARCHAR(30) NOT NULL,
  titulo_producto VARCHAR(180) NOT NULL,
  categoria VARCHAR(100),
  imagen VARCHAR(600),
  cantidad INT NOT NULL,
  precio_unitario INT NOT NULL,
  subtotal INT NOT NULL,
  CONSTRAINT fk_detalle_boleta FOREIGN KEY (boleta_id) REFERENCES boletas(id) ON DELETE CASCADE,
  CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES productos(id) ON DELETE SET NULL
);
