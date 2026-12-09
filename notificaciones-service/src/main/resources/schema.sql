CREATE TABLE IF NOT EXISTS tc_pendiente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    servicio VARCHAR(64) NOT NULL,
    cuerpo TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_notificaciones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    eventoId VARCHAR(500) UNIQUE,
    destinatario VARCHAR(500),
    mensaje VARCHAR(500),
    fecha VARCHAR(500),
    leido BOOLEAN,
    creado VARCHAR(40) NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_notificaciones_lock (id BIGINT PRIMARY KEY);
INSERT INTO tc_notificaciones_lock (id) SELECT 1 WHERE NOT EXISTS (SELECT id FROM tc_notificaciones_lock WHERE id=1);
