-- Schema de base de datos para appColegioRest
-- Se ejecuta automáticamente si Spring Boot inicializa el datasource.

-- Tabla de roles (mejora semántica para id_rol en usuarios)
CREATE TABLE IF NOT EXISTS roles (
    id_rol INT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Insertar roles básicos (no duplicar si ya existen)
INSERT INTO roles (id_rol, nombre) VALUES
    (1, 'ADMIN'),
    (2, 'ALUMNO'),
    (3, 'APODERADO'),
    (4, 'PROFESOR')
ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

-- Usuarios (apoderados, alumnos, profesores se guardan aquí)
CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(150) NOT NULL,
    email VARCHAR(150) DEFAULT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    id_rol INT NOT NULL,
    estado TINYINT(1) NOT NULL DEFAULT 1,
    telefono_whatsapp VARCHAR(30) DEFAULT NULL,
    whatsapp_apikey VARCHAR(255) DEFAULT NULL,
    FOREIGN KEY (id_rol) REFERENCES roles(id_rol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS cursos (
    id_curso INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    descripcion VARCHAR(255) DEFAULT NULL,
    id_profesor INT DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla de profesores para satisfacer la FK desde `cursos` (si la DB previa la usa)
CREATE TABLE IF NOT EXISTS profesores (
    id_profesor INT PRIMARY KEY,
    nombre VARCHAR(150) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS alumnos (
    id_alumno INT PRIMARY KEY,
    id_curso INT NOT NULL,
    id_apoderado INT NOT NULL,
    FOREIGN KEY (id_alumno) REFERENCES usuarios(id_usuario) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (id_apoderado) REFERENCES usuarios(id_usuario) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS notas (
    id_nota INT AUTO_INCREMENT PRIMARY KEY,
    id_alumno INT NOT NULL,
    id_curso INT NOT NULL,
    calificacion DOUBLE NOT NULL,
    unidad INT NOT NULL,
    FOREIGN KEY (id_alumno) REFERENCES usuarios(id_usuario) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS asistencias (
    id_asistencia INT AUTO_INCREMENT PRIMARY KEY,
    id_clase INT NOT NULL,
    id_alumno INT NOT NULL,
    fecha DATE NOT NULL,
    tipo VARCHAR(50) DEFAULT NULL,
    observacion VARCHAR(255) DEFAULT NULL,
    FOREIGN KEY (id_alumno) REFERENCES usuarios(id_usuario) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS justificaciones (
    id_justificacion INT AUTO_INCREMENT PRIMARY KEY,
    id_asistencia INT NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    estado VARCHAR(50) DEFAULT NULL,
    respuesta_profesor VARCHAR(255) DEFAULT NULL,
    -- ============================================================
    -- Script completo: DROP y CREATE de tablas + datos de matricula/ejemplo
    -- Se eliminan tablas existentes para recrear todo desde cero cada ejecución.
    -- ============================================================

    -- Eliminar tablas en orden seguro (hijos primero)
    DROP TABLE IF EXISTS justificaciones;
    DROP TABLE IF EXISTS asistencias;
    DROP TABLE IF EXISTS notas;
    DROP TABLE IF EXISTS clases;
    DROP TABLE IF EXISTS alumnos;
    DROP TABLE IF EXISTS cursos;
    DROP TABLE IF EXISTS profesores;
    DROP TABLE IF EXISTS usuarios;
    DROP TABLE IF EXISTS roles;

    -- ==========================================
    -- 1. CREACIÓN DE TABLAS
    -- ==========================================

    CREATE TABLE roles (
        id_rol INT AUTO_INCREMENT PRIMARY KEY,
        nombre VARCHAR(50) NOT NULL UNIQUE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    CREATE TABLE usuarios (
        id_usuario INT AUTO_INCREMENT PRIMARY KEY,
        codigo VARCHAR(20) NOT NULL UNIQUE,
        nombre VARCHAR(150) NOT NULL,
        email VARCHAR(150) DEFAULT NULL UNIQUE,
        password VARCHAR(255) NOT NULL,
        id_rol INT NOT NULL,
        estado TINYINT(1) NOT NULL DEFAULT 1,
        telefono_whatsapp VARCHAR(30) DEFAULT NULL,
        whatsapp_apikey VARCHAR(255) DEFAULT NULL,
        FOREIGN KEY (id_rol) REFERENCES roles(id_rol)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    CREATE TABLE profesores (
        id_profesor INT PRIMARY KEY,
        FOREIGN KEY (id_profesor) REFERENCES usuarios(id_usuario) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    CREATE TABLE cursos (
        id_curso INT AUTO_INCREMENT PRIMARY KEY,
        nombre VARCHAR(120) NOT NULL,
        descripcion TEXT DEFAULT NULL,
        id_profesor INT NOT NULL,
        FOREIGN KEY (id_profesor) REFERENCES profesores(id_profesor) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    CREATE TABLE alumnos (
        id_alumno INT PRIMARY KEY,
        id_curso INT NOT NULL,
        id_apoderado INT NOT NULL,
        FOREIGN KEY (id_alumno) REFERENCES usuarios(id_usuario) ON DELETE CASCADE,
        FOREIGN KEY (id_curso) REFERENCES cursos(id_curso) ON DELETE CASCADE,
        FOREIGN KEY (id_apoderado) REFERENCES usuarios(id_usuario) ON DELETE RESTRICT
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    CREATE TABLE clases (
        id_clase INT AUTO_INCREMENT PRIMARY KEY,
        id_curso INT NOT NULL,
        fecha DATE NOT NULL,
        tema VARCHAR(200) DEFAULT NULL,
        FOREIGN KEY (id_curso) REFERENCES cursos(id_curso) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    CREATE TABLE asistencias (
        id_asistencia INT AUTO_INCREMENT PRIMARY KEY,
        id_clase INT NOT NULL,
        id_alumno INT NOT NULL,
        fecha DATE NOT NULL,
        tipo ENUM('ASISTIO','TARDE','FALTO') NOT NULL,
        observacion VARCHAR(200) DEFAULT NULL,
        UNIQUE (id_clase, id_alumno, fecha),
        FOREIGN KEY (id_clase) REFERENCES clases(id_clase) ON DELETE CASCADE,
        FOREIGN KEY (id_alumno) REFERENCES alumnos(id_alumno) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    CREATE TABLE justificaciones (
        id_justificacion INT AUTO_INCREMENT PRIMARY KEY,
        id_asistencia INT NOT NULL UNIQUE,
        motivo TEXT NOT NULL,
        estado ENUM('PENDIENTE','APROBADA','RECHAZADA') DEFAULT 'PENDIENTE',
        respuesta_profesor TEXT DEFAULT NULL,
        fecha_solicitud TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
        FOREIGN KEY (id_asistencia) REFERENCES asistencias(id_asistencia) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    CREATE TABLE notas (
        id_nota INT AUTO_INCREMENT PRIMARY KEY,
        id_alumno INT NOT NULL,
        id_curso INT NOT NULL,
        calificacion DECIMAL(4,2) NOT NULL,
        unidad INT NOT NULL,
        FOREIGN KEY (id_alumno) REFERENCES alumnos(id_alumno) ON DELETE CASCADE,
        FOREIGN KEY (id_curso) REFERENCES cursos(id_curso) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

    -- ==========================================
    -- 2. DATOS DE EJEMPLO (incluye matriculas)
    -- ==========================================

    -- Roles
    INSERT INTO roles (nombre) VALUES ('PROFESOR'), ('ALUMNO'), ('APODERADO')
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre);

    -- Usuarios (profesores, alumnos, apoderados)
    INSERT INTO usuarios (id_usuario, codigo, nombre, email, password, id_rol, estado, telefono_whatsapp) VALUES
    (1, 'P001', 'Carlos Ramírez', 'carlos@colegio.com', '123456', 1, 1, NULL),
    (2, 'P002', 'Ana Torres', 'ana@colegio.com', '123456', 1, 1, NULL),
    (3, 'A001', 'Juan Pérez', 'juan@colegio.com', '123456', 2, 1, NULL),
    (4, 'A002', 'María López', 'maria@colegio.com', '123456', 2, 1, NULL),
    (5, 'A003', 'Luis Gómez', 'luis@colegio.com', '123456', 2, 1, NULL),
    (6, 'A004', 'Sofía Díaz', 'sofia@colegio.com', '123456', 2, 1, NULL),
    (7, 'A005', 'Mauricio Laynes', 'mau@colegio.com', '123456', 2, 1, NULL),
    (8, 'A006', 'Diego Tello', 'diego.tello@gmail.com', '123456', 2, 1, NULL),
    (9, 'A007', 'Elena García', 'elena.garcia@outlook.com', '123456', 2, 1, NULL),
    (10, 'A008', 'Fernando Ruiz', 'fernando.ruiz@idat.edu.pe', '123456', 2, 1, NULL),
    (11, 'A009', 'Gabriela Soto', 'gabi.soto@colegio.com', '123456', 2, 1, NULL),
    (12, 'A010', 'Hugo Paredes', 'hugo.paredes@gmail.com', '123456', 2, 1, NULL),
    (13, 'A011', 'Isabella Castro', 'isabella.c@outlook.com', '123456', 2, 1, NULL),
    (14, 'A012', 'Javier Mendoza', 'javi.mendoza@idat.edu.pe', '123456', 2, 1, NULL),
    (15, 'A013', 'Karla Vivanco', 'karla.v@colegio.com', '123456', 2, 1, NULL),
    (16, 'A014', 'Leonardo Jara', 'leo.jara@gmail.com', '123456', 2, 1, NULL),
    (17, 'A015', 'Nicole Salas', 'nicole.salas@outlook.com', '123456', 2, 1, NULL),
    (18, 'AP001', 'Rosa Pérez', 'a18103155@idat.pe', '123456', 3, 1, NULL),
    (19, 'AP002', 'Miguel Rojas', 'a18103155@idat.pe', '123456', 3, 1, NULL),
    (20, 'AP003', 'Laura Díaz', 'a18103155@idat.pe', '123456', 3, 1, NULL),
    (21, 'AP004', 'Patricia Cruz', 'a18103155@idat.pe', '123456', 3, 1, NULL),
    (22, 'AP005', 'José Medina', 'a18103155@idat.pe', '123456', 3, 1, NULL),
    (23, 'AP006', 'Adriana Vega', 'a18103155@idat.pe', '123456', 3, 1, NULL),
    (24, 'AP007', 'Luis Paredes', 'a18103155@idat.pe', '123456', 3, 1, NULL)
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), email = VALUES(email), password = VALUES(password), id_rol = VALUES(id_rol), estado = VALUES(estado), telefono_whatsapp = VALUES(telefono_whatsapp);

    -- Profesores (referencian usuarios)
    INSERT INTO profesores (id_profesor) VALUES (1), (2)
    ON DUPLICATE KEY UPDATE id_profesor = id_profesor;

    -- Cursos
    INSERT INTO cursos (id_curso, nombre, descripcion, id_profesor) VALUES
    (1, 'Matemáticas', 'Curso de matemáticas básicas', 1),
    (2, 'Historia', 'Curso de historia universal', 2),
    (3, 'Programación Móvil', 'Desarrollo de apps con Android y Retrofit', 1),
    (4, 'Base de Datos II', 'Optimización y gestión de APIs REST', 1),
    (5, 'Calidad de Software', 'Automatización de pruebas y QA', 1)
    ON DUPLICATE KEY UPDATE nombre = VALUES(nombre), descripcion = VALUES(descripcion), id_profesor = VALUES(id_profesor);

    -- Matrículas (alumnos asociados a apoderados y cursos)
    INSERT INTO alumnos (id_alumno, id_curso, id_apoderado) VALUES
    (3, 1, 18), (4, 1, 19), (5, 2, 20), (6, 2, 20), (7, 3, 21),
    (8, 3, 21), (9, 3, 22), (10, 4, 22), (11, 4, 23), (12, 5, 23),
    (13, 5, 24), (14, 3, 24), (15, 5, 18), (16, 4, 19), (17, 2, 20)
    ON DUPLICATE KEY UPDATE id_curso = VALUES(id_curso), id_apoderado = VALUES(id_apoderado);

    -- Clases de ejemplo
    INSERT INTO clases (id_clase, id_curso, fecha, tema) VALUES
    (1, 1, '2026-03-01', 'Clase 1 Matemáticas'),
    (2, 2, '2026-03-01', 'Clase 1 Historia'),
    (3, 3, '2026-03-01', 'Clase 1 Programación')
    ON DUPLICATE KEY UPDATE id_curso = VALUES(id_curso), fecha = VALUES(fecha), tema = VALUES(tema);

    -- Asistencias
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
    (1, 4, '2026-05-12', 'ASISTIO', 'Registro de hoy')
    ON DUPLICATE KEY UPDATE id_clase = VALUES(id_clase), id_alumno = VALUES(id_alumno), fecha = VALUES(fecha), tipo = VALUES(tipo), observacion = VALUES(observacion);

    -- Justificaciones
    INSERT INTO justificaciones (id_asistencia, motivo, estado) VALUES
    (3, 'El alumno tuvo una cita médica de emergencia.', 'PENDIENTE'),
    (7, 'Descanso médico documentado.', 'PENDIENTE')
    ON DUPLICATE KEY UPDATE id_asistencia = VALUES(id_asistencia), motivo = VALUES(motivo), estado = VALUES(estado);

    -- Notas de ejemplo
    INSERT INTO notas (id_alumno, id_curso, calificacion, unidad) VALUES
    (3, 1, 14.50, 1),
    (4, 1, 16.00, 1),
    (5, 2, 12.00, 1),
    (6, 2, 15.00, 1)
    ON DUPLICATE KEY UPDATE calificacion = VALUES(calificacion), unidad = VALUES(unidad);

    -- WhatsApp: asignar numero de prueba a apoderados
    UPDATE usuarios SET telefono_whatsapp = '51906341103', whatsapp_apikey = NULL WHERE id_rol = 3;

    -- Fin del script
