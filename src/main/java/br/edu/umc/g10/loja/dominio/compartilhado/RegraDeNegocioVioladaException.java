package br.edu.umc.g10.loja.dominio.compartilhado;

/**
 * Indica que um dado ou uma ação viola uma regra da loja (por exemplo, CPF inválido ou estoque insuficiente).
 * A mensagem é escrita para ser exibida diretamente ao usuário.
 */
public class RegraDeNegocioVioladaException extends RuntimeException {

    public RegraDeNegocioVioladaException(String mensagem) {
        super(mensagem);
    }
}
