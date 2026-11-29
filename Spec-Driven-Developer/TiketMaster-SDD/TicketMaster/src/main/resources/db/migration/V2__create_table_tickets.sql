CREATE TABLE tickets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    evento_id BIGINT NOT NULL,
    clase VARCHAR(20) NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    poseedor VARCHAR(100) NULL,
    estado VARCHAR(20) NOT NULL,
    usado BOOLEAN NOT NULL DEFAULT FALSE,
    fecha_alta DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_tickets_evento
        FOREIGN KEY (evento_id) REFERENCES eventos(id) ON DELETE RESTRICT,
    CONSTRAINT chk_tickets_clase
        CHECK (clase IN ('POPULAR', 'VIP', 'MYT')),
    CONSTRAINT chk_tickets_precio
        CHECK (precio > 0),
    CONSTRAINT chk_tickets_estado
        CHECK (estado IN ('BORRADOR', 'DISPONIBLE', 'NO_DISPONIBLE', 'FINALIZADO', 'ELIMINADO')),
    INDEX idx_tickets_evento_estado (evento_id, estado),
    INDEX idx_tickets_poseedor (poseedor),
    INDEX idx_tickets_clase_estado (clase, estado)
);
