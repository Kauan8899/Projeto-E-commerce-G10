package br.edu.umc.g10.loja.aplicacao;

/**
 * Porta para criptografar e conferir senhas. A aplicação não depende do Spring Security diretamente:
 * a implementação com BCrypt fica em {@code infraestrutura.seguranca} (Inversão de Dependência).
 */
public interface CodificadorDeSenhas {

    String codificar(String senhaAberta);

    boolean confere(String senhaAberta, String senhaCriptografada);
}
