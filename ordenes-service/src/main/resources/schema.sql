CREATE TABLE IF NOT EXISTS tc_pendiente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    servicio VARCHAR(64) NOT NULL,
    cuerpo TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_ordenes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    incidenciaId BIGINT UNIQUE,
    tecnicoId BIGINT NOT NULL,
    descripcion VARCHAR(500) NOT NULL,
    estado VARCHAR(500) NOT NULL,
    observacion VARCHAR(500),
    tecnicoNombre VARCHAR(500),
    tecnicoEmail VARCHAR(500),
    planId BIGINT,
    activoId BIGINT,
    reservaId BIGINT,
    ocurrencia VARCHAR(500) UNIQUE,
    actor VARCHAR(500),
    creado VARCHAR(40) NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_ordenes_lock (id BIGINT PRIMARY KEY);
INSERT INTO tc_ordenes_lock (id) SELECT 1 WHERE NOT EXISTS (SELECT id FROM tc_ordenes_lock WHERE id=1);
