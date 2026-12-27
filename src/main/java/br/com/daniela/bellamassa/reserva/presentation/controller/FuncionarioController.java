package br.com.daniela.bellamassa.reserva.presentation.controller;

import br.com.daniela.bellamassa.reserva.application.ReservaService;
import br.com.daniela.bellamassa.reserva.presentation.dto.FuncionarioReservaResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class FuncionarioController {

    private final ReservaService reservaService;
    private final String funcionarioToken;

    public FuncionarioController(
            ReservaService reservaService,
            @Value("${app.funcionario.token:}") String funcionarioToken) {
        this.reservaService = reservaService;
        this.funcionarioToken = funcionarioToken;
    }

    @GetMapping("/status")
    public Map<String, String> status() {
        return Map.of("status", "online", "aplicacao", "Bella Massa");
    }

    @GetMapping("/funcionarios/reservas")
    public List<FuncionarioReservaResponse> reservas(
            @RequestParam LocalDate data,
            @RequestHeader(name = "X-Funcionario-Token", required = false) String token) {
        validarToken(token);
        return reservaService.reservasDaData(data);
    }

    private void validarToken(String token) {
        if (funcionarioToken.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE, "O acesso de funcionários ainda não foi configurado.");
        }
        byte[] tokenConfigurado = funcionarioToken.getBytes(StandardCharsets.UTF_8);
        byte[] tokenRecebido = token == null ? new byte[0] : token.getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(tokenConfigurado, tokenRecebido)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token de funcionário inválido.");
        }
    }
}