package br.com.daniela.bellamassa.reserva.domain;

import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

@Getter
public class Reserva {

    private final UUID id;
    private final Cliente cliente;
    private final LocalDate data;
    private final LocalTime horario;

    public Reserva(
            UUID id,
            Cliente cliente,
            LocalDate data,
            LocalTime horario) {

        this.id = ValidacaoDominio.obrigatorio(id, "Id não pode ser nulo");
        this.cliente = ValidacaoDominio.obrigatorio(cliente, "Cliente não pode ser nulo");
        this.data = ValidacaoDominio.obrigatorio(data, "Data não pode ser nula");
        this.horario = ValidacaoDominio.obrigatorio(horario, "Horário não pode ser nulo");

        if (!HorarioFuncionamento.estaAberto(this.data.getDayOfWeek(), this.horario)) {
            throw new IllegalArgumentException("Reserva fora do horário de funcionamento");
        }
    }

    public Reserva(
            Cliente cliente,
            LocalDate data,
            LocalTime horario) {

        this(UUID.randomUUID(), cliente, data, horario);
    }
}
