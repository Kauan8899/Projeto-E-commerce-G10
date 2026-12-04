package br.edu.umc.g10.loja.dominio.compartilhado;

/**
 * Validações reutilizadas pelos objetos do domínio. Centralizar as verificações aqui evita repetir
 * o mesmo {@code if} em cada classe e garante mensagens padronizadas para o usuário.
 */
public final class Regras {

    private Regras() {
    }

    /** Lança {@link RegraDeNegocioVioladaException} com a mensagem informada quando a condição é falsa. */
    public static void exigir(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new RegraDeNegocioVioladaException(mensagem);
        }
    }

    /** Garante que um valor obrigatório foi informado e o devolve. */
    public static <T> T obrigatorio(T valor, String nomeDoCampo) {
        exigir(valor != null, "Informe " + nomeDoCampo + ".");
        return valor;
    }

    /** Garante que um texto obrigatório foi preenchido e respeita o limite; devolve o texto sem espaços nas pontas. */
    public static String textoObrigatorio(String texto, String nomeDoCampo, int limiteDeCaracteres) {
        exigir(texto != null && !texto.isBlank(), "Informe " + nomeDoCampo + ".");
        return dentroDoLimite(texto.strip(), nomeDoCampo, limiteDeCaracteres);
    }

    /** Aceita um texto opcional: ausente vira texto vazio; presente precisa respeitar o limite. */
    public static String textoOpcional(String texto, String nomeDoCampo, int limiteDeCaracteres) {
        if (texto == null) {
            return "";
        }
        return dentroDoLimite(texto.strip(), nomeDoCampo, limiteDeCaracteres);
    }

    private static String dentroDoLimite(String texto, String nomeDoCampo, int limiteDeCaracteres) {
        exigir(texto.length() <= limiteDeCaracteres,
                "O campo " + nomeDoCampo + " aceita no máximo " + limiteDeCaracteres + " caracteres.");
        return texto;
    }
}
