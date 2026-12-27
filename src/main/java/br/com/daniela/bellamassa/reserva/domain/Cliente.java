package br.com.daniela.bellamassa.reserva.domain;

import lombok.Getter;

@Getter
public class Cliente {

    private final ClienteId id;
    private final String nome;
    private final String email;
    private final String celular;

    public Cliente(ClienteId id, String nome, String email, String celular) {
        this.id = ValidacaoDominio.obrigatorio(id, "Id não pode ser nulo");
        this.nome = ValidacaoDominio.textoObrigatorio(nome, "Nome não pode ser vazio");
        this.email = ValidacaoDominio.textoObrigatorio(email, "Email não pode ser vazio");
        this.celular = ValidacaoDominio.textoObrigatorio(celular, "Celular não pode ser vazio");
    }

    public Cliente(String nome, String email, String celular) {
        this(new ClienteId(), nome, email, celular);
    }
}
