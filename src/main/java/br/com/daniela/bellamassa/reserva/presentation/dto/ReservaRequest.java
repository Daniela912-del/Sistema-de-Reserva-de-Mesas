package br.com.daniela.bellamassa.reserva.presentation.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservaRequest(
        String nome,
        String email,
        String celular,
        LocalDate data,
        LocalTime horario) {
}