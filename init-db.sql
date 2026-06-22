-- ============================================
-- Script de Inicialización - Propiedad Horizontal
-- ============================================
-- Ejecutar este script en MySQL para crear la BD e insertar datos de ejemplo

-- 1. Crear la Base de Datos
CREATE DATABASE IF NOT EXISTS ph_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ph_db;

-- 2. Crear tabla APARTAMENTOS
CREATE TABLE IF NOT EXISTS apartamentos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    numero VARCHAR(50) NOT NULL UNIQUE,
    bloque VARCHAR(10) NOT NULL,
    area DOUBLE NOT NULL,
    ocupado BOOLEAN DEFAULT FALSE,
    notas TEXT,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Crear tabla RESIDENTES
CREATE TABLE IF NOT EXISTS residentes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    telefono VARCHAR(20) NOT NULL,
    apartamento_id BIGINT NOT NULL,
    rol VARCHAR(50) NOT NULL,
    activo BOOLEAN DEFAULT TRUE,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (apartamento_id) REFERENCES apartamentos(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 4. Crear tabla CUOTAS
CREATE TABLE IF NOT EXISTS cuotas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    apartamento_id BIGINT NOT NULL,
    monto DOUBLE NOT NULL,
    mes_pago VARCHAR(7) NOT NULL,
    estado VARCHAR(50) NOT NULL,
    fecha_pago TIMESTAMP NULL,
    descripcion VARCHAR(255),
    fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (apartamento_id) REFERENCES apartamentos(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================
-- INSERTAR DATOS DE EJEMPLO
-- ============================================

-- Insertar apartamentos
INSERT INTO apartamentos (numero, bloque, area, ocupado, notas) VALUES
('101', 'A', 85.5, TRUE, 'Apartamento tipo 3 alcobas'),
('102', 'A', 95.0, TRUE, 'Apartamento tipo 4 alcobas'),
('103', 'A', 75.5, FALSE, 'Apartamento tipo 2 alcobas'),
('201', 'B', 85.5, TRUE, 'Apartamento tipo 3 alcobas'),
('202', 'B', 65.0, FALSE, 'Apartamento tipo 1 alcoba'),
('301', 'C', 120.0, TRUE, 'Penthouse 4 alcobas');

-- Insertar residentes
INSERT INTO residentes (nombre, email, telefono, apartamento_id, rol, activo) VALUES
('Juan García', 'juan.garcia@email.com', '3105551111', 1, 'PROPIETARIO', TRUE),
('María López', 'maria.lopez@email.com', '3105552222', 1, 'INQUILINO', TRUE),
('Carlos Rodríguez', 'carlos.rodriguez@email.com', '3105553333', 2, 'PROPIETARIO', TRUE),
('Ana Martínez', 'ana.martinez@email.com', '3105554444', 2, 'INQUILINO', TRUE),
('Pedro Sánchez', 'pedro.sanchez@email.com', '3105555555', 4, 'PROPIETARIO', TRUE),
('Laura Fernández', 'laura.fernandez@email.com', '3105556666', 6, 'PROPIETARIO', TRUE);

-- Insertar cuotas
INSERT INTO cuotas (apartamento_id, monto, mes_pago, estado, descripcion) VALUES
-- Apartamento 101
(1, 250000, '2024-03', 'PAGADA', 'Cuota ordinaria marzo 2024'),
(1, 250000, '2024-04', 'PAGADA', 'Cuota ordinaria abril 2024'),
(1, 250000, '2024-05', 'PENDIENTE', 'Cuota ordinaria mayo 2024'),
(1, 250000, '2024-06', 'VENCIDA', 'Cuota ordinaria junio 2024'),

-- Apartamento 102
(2, 275000, '2024-03', 'PAGADA', 'Cuota ordinaria marzo 2024'),
(2, 275000, '2024-04', 'PAGADA', 'Cuota ordinaria abril 2024'),
(2, 275000, '2024-05', 'PENDIENTE', 'Cuota ordinaria mayo 2024'),

-- Apartamento 201
(4, 250000, '2024-03', 'PAGADA', 'Cuota ordinaria marzo 2024'),
(4, 250000, '2024-04', 'VENCIDA', 'Cuota ordinaria abril 2024'),
(4, 250000, '2024-05', 'VENCIDA', 'Cuota ordinaria mayo 2024'),

-- Apartamento 301
(6, 350000, '2024-03', 'PAGADA', 'Cuota ordinaria marzo 2024'),
(6, 350000, '2024-04', 'PAGADA', 'Cuota ordinaria abril 2024');

-- ============================================
-- CONSULTAS DE VERIFICACIÓN
-- ============================================

-- Ver todos los apartamentos
SELECT * FROM apartamentos;

-- Ver todos los residentes
SELECT * FROM residentes;

-- Ver todas las cuotas
SELECT * FROM cuotas;

-- Ver cuotas pendientes
SELECT c.*, a.numero as apartamento_numero FROM cuotas c
JOIN apartamentos a ON c.apartamento_id = a.id
WHERE c.estado = 'PENDIENTE';

-- Ver cuotas vencidas
SELECT c.*, a.numero as apartamento_numero FROM cuotas c
JOIN apartamentos a ON c.apartamento_id = a.id
WHERE c.estado = 'VENCIDA';

-- Ver ocupación por bloque
SELECT bloque, COUNT(*) as total, SUM(CASE WHEN ocupado = TRUE THEN 1 ELSE 0 END) as ocupados
FROM apartamentos
GROUP BY bloque;

-- ============================================
-- Estadísticas rápidas
-- ============================================

-- Total de apartamentos
SELECT COUNT(*) as total_apartamentos, SUM(CASE WHEN ocupado = TRUE THEN 1 ELSE 0 END) as ocupados FROM apartamentos;

-- Total de residentes activos
SELECT COUNT(*) as residentes_activos FROM residentes WHERE activo = TRUE;

-- Total de cuotas pendientes y vencidas
SELECT 
    SUM(CASE WHEN estado = 'PENDIENTE' THEN 1 ELSE 0 END) as pendientes,
    SUM(CASE WHEN estado = 'VENCIDA' THEN 1 ELSE 0 END) as vencidas,
    SUM(CASE WHEN estado = 'PENDIENTE' OR estado = 'VENCIDA' THEN monto ELSE 0 END) as total_deuda
FROM cuotas;
