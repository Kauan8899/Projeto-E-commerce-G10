package br.edu.umc.g10.loja.dominio.cliente;

import br.edu.umc.g10.loja.dominio.compartilhado.Regras;

/** CPF do cliente, guardado só com os 11 dígitos e validado pelos dígitos verificadores. */
public record Cpf(String numero) {

    private static final int QUANTIDADE_DE_DIGITOS = 11;

    public Cpf {
        numero = Regras.obrigatorio(numero, "o CPF").replaceAll("\\D", "");
        Regras.exigir(numero.length() == QUANTIDADE_DE_DIGITOS, "O CPF deve ter 11 dígitos.");
        Regras.exigir(!todosOsDigitosIguais(numero), "CPF inválido.");
        Regras.exigir(digitosVerificadoresConferem(numero), "CPF inválido.");
    }

    /** CPF no formato {@code 000.000.000-00}. */
    public String formatado() {
        return numero.substring(0, 3) + "." + numero.substring(3, 6) + "." + numero.substring(6, 9) + "-" + numero.substring(9);
    }

    @Override
    public String toString() {
        return formatado();
    }

    private static boolean todosOsDigitosIguais(String numero) {
        return numero.chars().distinct().count() == 1;
    }

    private static boolean digitosVerificadoresConferem(String numero) {
        return calcularDigito(numero, 9) == digitoNaPosicao(numero, 9)
                && calcularDigito(numero, 10) == digitoNaPosicao(numero, 10);
    }

    /** Aplica o cálculo oficial do dígito verificador sobre os primeiros {@code quantidadeDeDigitos} dígitos. */
    private static int calcularDigito(String numero, int quantidadeDeDigitos) {
        int soma = 0;
        for (int posicao = 0; posicao < quantidadeDeDigitos; posicao++) {
            soma += digitoNaPosicao(numero, posicao) * (quantidadeDeDigitos + 1 - posicao);
        }
        return (soma * 10) % 11 % 10;
    }

    private static int digitoNaPosicao(String numero, int posicao) {
        return numero.charAt(posicao) - '0';
    }
}
