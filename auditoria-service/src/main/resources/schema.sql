CREATE TABLE IF NOT EXISTS tc_pendiente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    servicio VARCHAR(64) NOT NULL,
    cuerpo TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_eventos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    eventoId VARCHAR(500) UNIQUE,
    actor VARCHAR(500),
    modulo VARCHAR(500),
    operacion VARCHAR(500),
    registroId BIGINT,
    fecha VARCHAR(500),
    creado VARCHAR(40) NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_eventos_lock (id BIGINT PRIMARY KEY);
INSERT INTO tc_eventos_lock (id) SELECT 1 WHERE NOT EXISTS (SELECT id FROM tc_eventos_lock WHERE id=1);
