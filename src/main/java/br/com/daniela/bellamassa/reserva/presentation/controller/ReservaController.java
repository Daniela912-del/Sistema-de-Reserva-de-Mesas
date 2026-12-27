package br.com.daniela.bellamassa.reserva.presentation.controller;

import br.com.daniela.bellamassa.reserva.application.ReservaService;
import br.com.daniela.bellamassa.reserva.presentation.dto.ReservaRequest;
import br.com.daniela.bellamassa.reserva.presentation.dto.ReservaResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    @GetMapping("/horarios")
    public List<String> horarios(@RequestParam LocalDate data) {
        return reservaService.horarios(data);
    }

    @PostMapping
    public ResponseEntity<ReservaResponse> criar(@RequestBody ReservaRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(reservaService.criar(request));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Esse horário acabou de ser reservado. Escolha outro horário.", exception);
        }
    }
}