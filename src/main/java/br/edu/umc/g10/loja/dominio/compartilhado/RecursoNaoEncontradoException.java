package br.edu.umc.g10.loja.dominio.compartilhado;

/** Indica que o cliente, produto ou pedido procurado não existe (ou não pertence a quem pediu). */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
