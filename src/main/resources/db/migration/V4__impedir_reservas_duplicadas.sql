DROP INDEX idx_reserva_data_horario;

CREATE UNIQUE INDEX uq_reserva_data_horario ON reserva (data, horario);