CREATE TABLE IF NOT EXISTS tc_pendiente (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    servicio VARCHAR(64) NOT NULL,
    cuerpo TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_movimientos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    repuestoId BIGINT NOT NULL,
    tipo VARCHAR(500) NOT NULL,
    cantidad BIGINT NOT NULL,
    ordenId BIGINT,
    movimientoOrigenId BIGINT,
    saldo BIGINT,
    creado VARCHAR(40) NOT NULL
);
CREATE TABLE IF NOT EXISTS tc_movimientos_lock (id BIGINT PRIMARY KEY);
INSERT INTO tc_movimientos_lock (id) SELECT 1 WHERE NOT EXISTS (SELECT id FROM tc_movimientos_lock WHERE id=1);
