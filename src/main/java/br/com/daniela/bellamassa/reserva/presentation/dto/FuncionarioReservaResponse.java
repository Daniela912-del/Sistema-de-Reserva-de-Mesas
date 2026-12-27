package br.com.daniela.bellamassa.reserva.presentation.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record FuncionarioReservaResponse(
        UUID id,
        String nome,
        String email,
        String celular,
        LocalDate data,
        LocalTime horario) {
}