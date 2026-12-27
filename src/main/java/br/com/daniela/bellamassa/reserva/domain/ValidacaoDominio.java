package br.com.daniela.bellamassa.reserva.domain;

final class ValidacaoDominio {

    private ValidacaoDominio() {
    }

    static <T> T obrigatorio(T valor, String mensagem) {
        if (valor == null) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor;
    }

    static String textoObrigatorio(String valor, String mensagem) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(mensagem);
        }
        return valor;
    }
}