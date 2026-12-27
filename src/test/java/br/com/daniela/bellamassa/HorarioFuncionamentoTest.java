package br.com.daniela.bellamassa;

import br.com.daniela.bellamassa.reserva.domain.HorarioFuncionamento;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class HorarioFuncionamentoTest {

    @Test
    void deveAbrirAs18HorasInclusive() {
        assertFalse(HorarioFuncionamento.estaAberto(DayOfWeek.MONDAY, LocalTime.of(17, 59)));
        assertTrue(HorarioFuncionamento.estaAberto(DayOfWeek.MONDAY, LocalTime.of(18, 0)));
    }

    @Test
    void deveFecharAs23HorasNosDiasComuns() {
        assertTrue(HorarioFuncionamento.estaAberto(DayOfWeek.MONDAY, LocalTime.of(22, 59)));
        assertFalse(HorarioFuncionamento.estaAberto(DayOfWeek.MONDAY, LocalTime.of(23, 0)));
    }

    @Test
    void deveFecharAs23e30NaSextaESabado() {
        for (DayOfWeek dia : new DayOfWeek[]{DayOfWeek.FRIDAY, DayOfWeek.SATURDAY}) {
            assertTrue(HorarioFuncionamento.estaAberto(dia, LocalTime.of(23, 29)));
            assertFalse(HorarioFuncionamento.estaAberto(dia, LocalTime.of(23, 30)));
        }
    }

    @Test
    void deveRejeitarDiaOuHorarioNulo() {
        assertThrows(NullPointerException.class,
                () -> HorarioFuncionamento.estaAberto(null, LocalTime.of(20, 0)));
        assertThrows(NullPointerException.class,
                () -> HorarioFuncionamento.estaAberto(DayOfWeek.MONDAY, null));
    }
}
