-- Esquema mínimo para pruebas en H2
DROP TABLE IF EXISTS alumnos;
DROP TABLE IF EXISTS cursos;
DROP TABLE IF EXISTS usuarios;
DROP TABLE IF EXISTS roles;

CREATE TABLE roles (
  id_rol INT PRIMARY KEY,
  nombre VARCHAR(50) NOT NULL
);

CREATE TABLE usuarios (
  id_usuario INT AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(20) NOT NULL UNIQUE,
  nombre VARCHAR(150) NOT NULL,
  email VARCHAR(150),
  password VARCHAR(255) NOT NULL,
  id_rol INT NOT NULL,
  estado BOOLEAN DEFAULT TRUE,
  telefono_whatsapp VARCHAR(30),
  whatsapp_apikey VARCHAR(255),
  FOREIGN KEY (id_rol) REFERENCES roles(id_rol)
);

CREATE TABLE cursos (
  id_curso INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  descripcion TEXT,
  id_profesor INT
);

CREATE TABLE alumnos (
  id_alumno INT PRIMARY KEY,
  id_curso INT NOT NULL,
  id_apoderado INT NOT NULL,
  FOREIGN KEY (id_alumno) REFERENCES usuarios(id_usuario),
  FOREIGN KEY (id_apoderado) REFERENCES usuarios(id_usuario)
);

-- Datos de prueba
INSERT INTO roles (id_rol, nombre) VALUES (1,'PROFESOR'), (2,'ALUMNO'), (3,'APODERADO');

INSERT INTO usuarios (codigo, nombre, email, password, id_rol, estado) VALUES
('AP001','Rosa Pérez','rosa@local','pass',3,TRUE),
('A001','Juan Pérez','juan@local','pass',2,TRUE),
('P001','Carlos Ramírez','carlos@local','pass',1,TRUE);

-- Asignar ids automáticos a usuarios insertados: H2 auto-increment starts from 1

-- Insertar alumno relacionando con apoderado
INSERT INTO alumnos (id_alumno, id_curso, id_apoderado) VALUES (2, 1, 1);

INSERT INTO cursos (nombre, descripcion, id_profesor) VALUES ('Matemáticas','Curso',3);
