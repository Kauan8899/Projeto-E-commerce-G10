package br.edu.umc.g10.loja.dominio.cliente;

import br.edu.umc.g10.loja.dominio.compartilhado.Regras;

/** Telefone brasileiro com DDD: 10 dígitos (fixo) ou 11 dígitos (celular). */
public record Telefone(String numero) {

    public Telefone {
        numero = Regras.obrigatorio(numero, "o telefone").replaceAll("\\D", "");
        Regras.exigir(numero.matches("\\d{10,11}"), "Informe o telefone com DDD (10 ou 11 dígitos).");
    }

    /** Telefone no formato {@code (11) 98765-4321} ou {@code (11) 3456-7890}. */
    public String formatado() {
        int inicioDoSufixo = numero.length() - 4;
        return "(" + numero.substring(0, 2) + ") " + numero.substring(2, inicioDoSufixo) + "-" + numero.substring(inicioDoSufixo);
    }

    @Override
    public String toString() {
        return formatado();
    }
}
