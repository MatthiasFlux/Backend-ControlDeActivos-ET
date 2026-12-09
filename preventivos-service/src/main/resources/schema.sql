CREATE TABLE IF NOT EXISTS tc_pendiente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    servicio VARCHAR(64) NOT NULL,
    cuerpo TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_planes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activoId BIGINT NOT NULL,
    tecnicoId BIGINT NOT NULL,
    actividad VARCHAR(500) NOT NULL,
    frecuenciaDias BIGINT NOT NULL,
    proximaFecha VARCHAR(500) NOT NULL,
    tecnicoNombre VARCHAR(500),
    tecnicoEmail VARCHAR(500),
    ultimaOrdenId BIGINT,
    creado VARCHAR(40) NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_planes_lock (id BIGINT PRIMARY KEY);
INSERT INTO tc_planes_lock (id) SELECT 1 WHERE NOT EXISTS (SELECT id FROM tc_planes_lock WHERE id=1);
