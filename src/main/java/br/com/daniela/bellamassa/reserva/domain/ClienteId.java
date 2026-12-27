package br.com.daniela.bellamassa.reserva.domain;

import java.util.UUID;

public record ClienteId(UUID id) {
    // Construtor Canônico (Valida a entrada)
    public ClienteId {
        ValidacaoDominio.obrigatorio(id, "O ID não pode ser nulo");
    }

    // Construtor Alternativo (Gera UUID automaticamente)
    public ClienteId() {
        this(UUID.randomUUID());
    }
}
