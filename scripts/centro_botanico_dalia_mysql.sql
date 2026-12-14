DROP DATABASE IF EXISTS centro_botanico_dalia;
CREATE DATABASE centro_botanico_dalia CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE centro_botanico_dalia;

-- Tipos de planta
CREATE TABLE tipo_planta(
    id_tipo INT NOT NULL,
    descripcion VARCHAR(30) NOT NULL,

    CONSTRAINT pk_tipo_planta PRIMARY KEY (id_tipo),
    CONSTRAINT  uq_tipo_planta_descripcion UNIQUE (descripcion)
);

-- Tabla Encargado
CREATE TABLE encargado(
    rut VARCHAR(15) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    correo VARCHAR(120) NOT NULL,

    CONSTRAINT pk_encargado PRIMARY KEY(rut)
);

-- Planta
CREATE TABLE planta(
    id INT NOT NULL AUTO_INCREMENT,
    id_tipo INT NOT NULL,
    rut_encargado VARCHAR(15) NOT NULL,
    codigo_unico VARCHAR(10) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    edad_meses INT NOT NULL,
    altura_cm DOUBLE NOT NULL,
    estado VARCHAR(30) NOT NULL,

    especie VARCHAR(100) NULL,
    requiere_sombra BOOLEAN NULL,
    en_floracion BOOLEAN NULL,
    nivel_riego VARCHAR(20) NULL,
    disponible_intercambio BOOLEAN NOT NULL,

    CONSTRAINT pk_planta PRIMARY KEY (id),

    CONSTRAINT uq_planta_codigo_unico UNIQUE (codigo_unico),

    CONSTRAINT fk_planta_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_planta(id_tipo),
    CONSTRAINT fk_planta_encargado FOREIGN KEY (rut_encargado) REFERENCES encargado(rut),

    CONSTRAINT ck_planta_edad_meses CHECK (edad_meses >= 0),
    CONSTRAINT ck_planta_altura_cm CHECK (altura_cm > 0),
    CONSTRAINT ck_planta_nivel_riego CHECK (nivel_riego IS NULL OR nivel_riego IN ('Escaso','Moderado'))
);


-- Datos iniciales
INSERT INTO tipo_planta(id_tipo, descripcion) VALUES (1, 'Planta Interior');
INSERT INTO tipo_planta(id_tipo, descripcion) VALUES (2, 'Planta Suculenta')