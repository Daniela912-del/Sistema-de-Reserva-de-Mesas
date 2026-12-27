package br.com.daniela.bellamassa;

import br.com.daniela.bellamassa.reserva.infrastructure.persistence.repository.ClienteRepository;
import br.com.daniela.bellamassa.reserva.infrastructure.persistence.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:reservas;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
@AutoConfigureMockMvc
class ReservaControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @BeforeEach
    void limparReservas() {
        reservaRepository.deleteAll();
        clienteRepository.deleteAll();
    }

    @Test
    void deveServirAPaginaInstitucional() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(forwardedUrl("index.html"));

        mockMvc.perform(get("/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("Cozinha italiana")));
    }

    @Test
    void deveExporStatusComAIdentidadeDaAplicacao() throws Exception {
        mockMvc.perform(get("/api/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("online"))
                .andExpect(jsonPath("$.aplicacao").value("Bella Massa"));
    }

    @Test
    void deveConsultarHorariosDeAcordoComODiaDaSemana() throws Exception {
        LocalDate sexta = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.FRIDAY));

        mockMvc.perform(get("/api/reservas/horarios").param("data", sexta.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(11)))
                .andExpect(jsonPath("$[0]").value("18:00"))
                .andExpect(jsonPath("$[10]").value("23:00"));
    }

    @Test
    void deveSalvarPedidoDeReservaEDevolverSomenteDadosDaReserva() throws Exception {
        LocalDate sexta = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.FRIDAY));
        String conteudo = """
                {
                  "nome": "Ana Souza",
                  "email": "ana@example.com",
                  "celular": "11999999999",
                  "data": "%s",
                  "horario": "19:00"
                }
                """.formatted(sexta);

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(conteudo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.data").value(sexta.toString()))
                .andExpect(jsonPath("$.horario").value("19:00"))
                .andExpect(jsonPath("$.email").doesNotExist());

        org.junit.jupiter.api.Assertions.assertEquals(1, reservaRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(1, clienteRepository.count());
    }

    @Test
    void deveRecusarHorarioForaDosHorariosOferecidosSemPersistirDados() throws Exception {
        LocalDate sexta = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.FRIDAY));
        String conteudo = """
                {
                  "nome": "Ana Souza",
                  "email": "ana@example.com",
                  "celular": "11999999999",
                  "data": "%s",
                  "horario": "18:05"
                }
                """.formatted(sexta);

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(conteudo))
                .andExpect(status().isBadRequest());

        org.junit.jupiter.api.Assertions.assertEquals(0, reservaRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(0, clienteRepository.count());
    }
}