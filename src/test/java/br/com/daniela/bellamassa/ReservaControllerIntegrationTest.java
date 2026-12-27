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
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:reservas;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "app.cors.allowed-origins=https://bella-massa.example",
        "app.funcionario.token=segredo-funcionario-teste"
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
    void deveNegarAListagemDeReservasSemTokenDeFuncionario() throws Exception {
        mockMvc.perform(get("/api/funcionarios/reservas")
                        .param("data", LocalDate.now().toString()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveListarDadosDaReservaParaFuncionarioAutorizado() throws Exception {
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
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/funcionarios/reservas")
                        .param("data", sexta.toString())
                        .header("X-Funcionario-Token", "segredo-funcionario-teste"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome").value("Ana Souza"))
                .andExpect(jsonPath("$[0].email").value("ana@example.com"))
                .andExpect(jsonPath("$[0].celular").value("11999999999"))
                .andExpect(jsonPath("$[0].data").value(sexta.toString()))
                .andExpect(jsonPath("$[0].horario", containsString("19:00")));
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
    void devePermitirConsultaDeHorariosPeloDominioDoSite() throws Exception {
        mockMvc.perform(options("/api/reservas/horarios")
                        .header("Origin", "https://bella-massa.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://bella-massa.example"))
                .andExpect(header().string("Access-Control-Allow-Methods", containsString("GET")));
    }

    @Test
    void devePermitirPreflightDoTokenDaAgendaDeFuncionarios() throws Exception {
        mockMvc.perform(options("/api/funcionarios/reservas")
                        .header("Origin", "https://bella-massa.example")
                        .header("Access-Control-Request-Method", "GET")
                        .header("Access-Control-Request-Headers", "X-Funcionario-Token"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://bella-massa.example"))
                .andExpect(header().string("Access-Control-Allow-Headers", containsString("X-Funcionario-Token")));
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
    void deveOcultarHorarioQueJaFoiReservado() throws Exception {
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
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/reservas/horarios").param("data", sexta.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", not(hasItem("19:00"))));
    }

    @Test
    void deveRecusarUmaReservaEmHorarioJaOcupado() throws Exception {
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
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(conteudo))
                .andExpect(status().isConflict());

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