CREATE TABLE IF NOT EXISTS tc_pendiente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    servicio VARCHAR(64) NOT NULL,
    cuerpo TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_inspecciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    activoId BIGINT NOT NULL,
    fecha VARCHAR(500) NOT NULL,
    hallazgo VARCHAR(500) NOT NULL,
    resultado VARCHAR(500) NOT NULL,
    creado VARCHAR(40) NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_inspecciones_lock (id BIGINT PRIMARY KEY);
INSERT INTO tc_inspecciones_lock (id) SELECT 1 WHERE NOT EXISTS (SELECT id FROM tc_inspecciones_lock WHERE id=1);
