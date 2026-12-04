package br.edu.umc.g10.loja.dominio.compartilhado;

/** Indica a tentativa de cadastrar um dado que precisa ser único e já existe (e-mail, CPF ou SKU). */
public class DadoDuplicadoException extends RegraDeNegocioVioladaException {

    public DadoDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
