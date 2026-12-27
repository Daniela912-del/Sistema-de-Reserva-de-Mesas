package br.com.daniela.bellamassa.reserva.presentation.dto;

import java.time.LocalDate;
import java.util.UUID;

public record ReservaResponse(UUID id, LocalDate data, String horario) {
}