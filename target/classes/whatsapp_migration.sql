-- ============================================================
-- Script completo de BD con WhatsApp integrado
-- Ejecutar este script COMPLETO en MySQL Workbench
-- ============================================================

DROP DATABASE IF EXISTS colegio2;
CREATE DATABASE colegio2;
USE colegio2;

-- ==========================================
-- 1. CREACIÓN DE TABLAS
-- ==========================================

CREATE TABLE roles (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    password VARCHAR(255) NOT NULL,
    id_rol INT NOT NULL,
    estado BOOLEAN DEFAULT TRUE,
    telefono_whatsapp VARCHAR(20) NULL COMMENT 'Numero con codigo de pais, ej: 51999999999',
    whatsapp_apikey   VARCHAR(50) NULL  COMMENT 'API key obtenida de CallMeBot',
    FOREIGN KEY (id_rol) REFERENCES roles(id_rol) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE profesores (
    id_profesor INT PRIMARY KEY,
    FOREIGN KEY (id_profesor) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE cursos (
    id_curso INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT,
    id_profesor INT NOT NULL,
    FOREIGN KEY (id_profesor) REFERENCES profesores(id_profesor) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE alumnos (
    id_alumno INT PRIMARY KEY,
    id_curso INT NOT NULL,
    id_apoderado INT NOT NULL,
    FOREIGN KEY (id_alumno) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
    FOREIGN KEY (id_curso) REFERENCES cursos(id_curso) ON DELETE CASCADE,
    FOREIGN KEY (id_apoderado) REFERENCES usuarios(id_usuario) ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE clases (
    id_clase INT AUTO_INCREMENT PRIMARY KEY,
    id_curso INT NOT NULL,
    fecha DATE NOT NULL,
    tema VARCHAR(200),
    FOREIGN KEY (id_curso) REFERENCES cursos(id_curso) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE asistencias (
    id_asistencia INT AUTO_INCREMENT PRIMARY KEY,
    id_clase INT NOT NULL,
    id_alumno INT NOT NULL,
    fecha DATE NOT NULL,
    tipo ENUM('ASISTIO','TARDE','FALTO') NOT NULL,
    observacion VARCHAR(200),
    UNIQUE (id_clase, id_alumno, fecha),
    FOREIGN KEY (id_clase) REFERENCES cursos(id_curso) ON DELETE CASCADE,
    FOREIGN KEY (id_alumno) REFERENCES alumnos(id_alumno) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE justificaciones (
    id_justificacion INT AUTO_INCREMENT PRIMARY KEY,
    id_asistencia INT NOT NULL UNIQUE,
    motivo TEXT NOT NULL,
    estado ENUM('PENDIENTE', 'APROBADA', 'RECHAZADA') DEFAULT 'PENDIENTE',
    respuesta_profesor TEXT,
    fecha_solicitud TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_asistencia) REFERENCES asistencias(id_asistencia) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE notas (
    id_nota INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno INT NOT NULL,
    id_curso INT NOT NULL,
    calificacion DECIMAL(4,2) NOT NULL,
    unidad INT NOT NULL,
    FOREIGN KEY (id_alumno) REFERENCES alumnos(id_alumno) ON DELETE CASCADE,
    FOREIGN KEY (id_curso) REFERENCES cursos(id_curso) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ==========================================
-- 2. DATOS
-- ==========================================

INSERT INTO roles (nombre) VALUES ('PROFESOR'), ('ALUMNO'), ('APODERADO');

INSERT INTO usuarios (id_usuario, codigo, nombre, email, password, id_rol, estado) VALUES
(1, 'P001', 'Carlos Ramírez', 'carlos@colegio.com', '123456', 1, 1),
(2, 'P002', 'Ana Torres', 'ana@colegio.com', '123456', 1, 1),
(3, 'A001', 'Juan Pérez', 'juan@colegio.com', '123456', 2, 1),
(4, 'A002', 'María López', 'maria@colegio.com', '123456', 2, 1),
(5, 'A003', 'Luis Gómez', 'luis@colegio.com', '123456', 2, 1),
(6, 'A004', 'Sofía Díaz', 'sofia@colegio.com', '123456', 2, 1),
(7, 'A005', 'Mauricio Laynes', 'mau@colegio.com', '123456', 2, 1),
(8, 'A006', 'Diego Tello', 'diego.tello@gmail.com', '123456', 2, 1),
(9, 'A007', 'Elena García', 'elena.garcia@outlook.com', '123456', 2, 1),
(10, 'A008', 'Fernando Ruiz', 'fernando.ruiz@idat.edu.pe', '123456', 2, 1),
(11, 'A009', 'Gabriela Soto', 'gabi.soto@colegio.com', '123456', 2, 1),
(12, 'A010', 'Hugo Paredes', 'hugo.paredes@gmail.com', '123456', 2, 1),
(13, 'A011', 'Isabella Castro', 'isabella.c@outlook.com', '123456', 2, 1),
(14, 'A012', 'Javier Mendoza', 'javi.mendoza@idat.edu.pe', '123456', 2, 1),
(15, 'A013', 'Karla Vivanco', 'karla.v@colegio.com', '123456', 2, 1),
(16, 'A014', 'Leonardo Jara', 'leo.jara@gmail.com', '123456', 2, 1),
(17, 'A015', 'Nicole Salas', 'nicole.salas@outlook.com', '123456', 2, 1),
(18, 'AP001', 'Rosa Pérez', 'a18103155@idat.pe', '123456', 3, 1),
(19, 'AP002', 'Miguel Rojas', 'a18103155@idat.pe', '123456', 3, 1),
(20, 'AP003', 'Laura Díaz', 'a18103155@idat.pe', '123456', 3, 1),
(21, 'AP004', 'Patricia Cruz', 'a18103155@idat.pe', '123456', 3, 1),
(22, 'AP005', 'José Medina', 'a18103155@idat.pe', '123456', 3, 1),
(23, 'AP006', 'Adriana Vega', 'a18103155@idat.pe', '123456', 3, 1),
(24, 'AP007', 'Luis Paredes', 'a18103155@idat.pe', '123456', 3, 1);

INSERT INTO profesores (id_profesor) VALUES (1), (2);

INSERT INTO cursos (id_curso, nombre, descripcion, id_profesor) VALUES
(1, '1ro Secundaria', 'Primer año de secundaria', 1),
(2, '2do Secundaria', 'Segundo año de secundaria', 2),
(3, '3ro Secundaria', 'Tercer año de secundaria', 1),
(4, '1ro Secundaria - Especial', 'Aula para secciones especiales', 1),
(5, '2do Secundaria - Refuerzo', 'Programa de refuerzo académico', 1);

INSERT INTO alumnos (id_alumno, id_curso, id_apoderado) VALUES
(3, 1, 18), (4, 1, 19), (5, 2, 20), (6, 2, 20), (7, 3, 21),
(8, 3, 21), (9, 3, 22), (10, 4, 22), (11, 4, 23), (12, 5, 23),
(13, 5, 24), (14, 3, 24), (15, 5, 18), (16, 4, 19), (17, 2, 20);

INSERT INTO asistencias (id_clase, id_alumno, fecha, tipo, observacion) VALUES
(1, 3, '2026-03-01', 'ASISTIO', 'Puntual'),
(1, 4, '2026-03-01', 'ASISTIO', 'Participativo'),
(1, 3, '2026-03-02', 'FALTO', 'Falta por salud'),
(1, 4, '2026-03-02', 'ASISTIO', NULL),
(2, 5, '2026-03-01', 'ASISTIO', NULL),
(2, 6, '2026-03-01', 'TARDE', 'Llegó tarde 10 min'),
(2, 5, '2026-03-02', 'FALTO', 'Enfermo'),
(2, 6, '2026-03-02', 'ASISTIO', NULL),
(1, 3, '2026-05-12', 'ASISTIO', 'Registro de hoy'),
(1, 4, '2026-05-12', 'ASISTIO', 'Registro de hoy');

INSERT INTO justificaciones (id_asistencia, motivo, estado) VALUES
(3, 'El alumno tuvo una cita médica de emergencia.', 'PENDIENTE'),
(7, 'Descanso médico documentado.', 'PENDIENTE');

-- ==========================================
-- 3. WHATSAPP — número de prueba (tu celular)
-- Todos los apoderados apuntan al mismo número para pruebas
-- ==========================================
UPDATE usuarios
SET telefono_whatsapp = '51906341103',
    whatsapp_apikey   = NULL          -- <-- REEMPLAZAR cuando actives CallMeBot
WHERE id_rol = 3;

-- ==========================================
-- PASO FINAL PARA ACTIVAR WHATSAPP:
-- 1. En tu WhatsApp, guarda el número +34 644 60 49 16
-- 2. Envíale: "I allow callmebot to send me messages"
-- 3. Recibirás tu API key (ej: 1234567)
-- 4. Ejecuta este UPDATE con tu apikey real:
--
-- UPDATE usuarios SET whatsapp_apikey = 'TU_APIKEY_AQUI' WHERE id_rol = 3;
-- ==========================================
