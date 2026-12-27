CREATE TABLE reserva (
    id UUID PRIMARY KEY,
    cliente_id UUID NOT NULL,
    data DATE NOT NULL,
    horario TIME NOT NULL,
    CONSTRAINT fk_reserva_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id)
);

CREATE INDEX idx_reserva_cliente_id ON reserva (cliente_id);
CREATE INDEX idx_reserva_data_horario ON reserva (data, horario);