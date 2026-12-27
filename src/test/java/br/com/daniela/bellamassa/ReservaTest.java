package br.com.daniela.bellamassa;

import br.com.daniela.bellamassa.reserva.domain.Cliente;
import br.com.daniela.bellamassa.reserva.domain.ClienteId;
import br.com.daniela.bellamassa.reserva.domain.Reserva;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ReservaTest {

    private final Cliente cliente = new Cliente("Ana", "ana@example.com", "11999999999");
    private final LocalDate sextaFeira = LocalDate.of(2026, 12, 25);

    @Test
    void deveCriarReservaNoHorarioDeFuncionamento() {
        Reserva reserva = new Reserva(cliente, sextaFeira, LocalTime.of(23, 15));

        assertNotNull(reserva.getId());
        assertSame(cliente, reserva.getCliente());
        assertEquals(sextaFeira, reserva.getData());
        assertEquals(LocalTime.of(23, 15), reserva.getHorario());
    }

    @Test
    void devePreservarIdInformado() {
        UUID id = UUID.randomUUID();
        Reserva reserva = new Reserva(id, cliente, sextaFeira, LocalTime.of(20, 0));
        assertEquals(id, reserva.getId());
    }

    @Test
    void deveRejeitarReservaForaDoHorario() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reserva(cliente, sextaFeira, LocalTime.of(17, 59)));
        assertThrows(IllegalArgumentException.class,
                () -> new Reserva(cliente, sextaFeira, LocalTime.of(23, 30)));
    }

    @Test
    void deveRejeitarDadosNulos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Reserva(null, cliente, sextaFeira, LocalTime.of(20, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> new Reserva(null, sextaFeira, LocalTime.of(20, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> new Reserva(cliente, null, LocalTime.of(20, 0)));
        assertThrows(IllegalArgumentException.class,
                () -> new Reserva(cliente, sextaFeira, null));
    }

    @Test
    void deveValidarDadosDoCliente() {
        assertNotNull(cliente.getId());
        assertEquals("Ana", cliente.getNome());
        assertThrows(IllegalArgumentException.class,
                () -> new Cliente(null, "Ana", "ana@example.com", "11999999999"));
        assertThrows(IllegalArgumentException.class,
                () -> new Cliente(" ", "ana@example.com", "11999999999"));
        assertThrows(IllegalArgumentException.class,
                () -> new Cliente("Ana", "", "11999999999"));
        assertThrows(IllegalArgumentException.class,
                () -> new Cliente("Ana", "ana@example.com", ""));
        assertThrows(IllegalArgumentException.class, () -> new ClienteId(null));
    }
}
