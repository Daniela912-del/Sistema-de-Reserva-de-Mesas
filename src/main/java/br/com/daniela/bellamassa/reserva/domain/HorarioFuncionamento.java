package br.com.daniela.bellamassa.reserva.domain;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Objects;

public final class HorarioFuncionamento {

    private static final LocalTime ABERTURA = LocalTime.of(18, 0);
    private static final LocalTime FECHAMENTO_PADRAO = LocalTime.of(23, 0);
    private static final LocalTime FECHAMENTO_ESTENDIDO = LocalTime.of(23, 30);

    private HorarioFuncionamento() {
    }

    public static LocalTime abertura() {
        return ABERTURA;
    }

    public static LocalTime fechamento(DayOfWeek dia) {
        Objects.requireNonNull(dia, "Dia não pode ser nulo");

        if (dia == DayOfWeek.FRIDAY || dia == DayOfWeek.SATURDAY) {
            return FECHAMENTO_ESTENDIDO;
        }
        return FECHAMENTO_PADRAO;
    }

    public static boolean estaAberto(DayOfWeek dia, LocalTime horario) {
        Objects.requireNonNull(dia, "Dia não pode ser nulo");
        Objects.requireNonNull(horario, "Horário não pode ser nulo");
        return !horario.isBefore(abertura()) && horario.isBefore(fechamento(dia));
    }
}
