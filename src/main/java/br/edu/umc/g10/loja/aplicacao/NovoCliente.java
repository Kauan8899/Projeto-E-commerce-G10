package br.edu.umc.g10.loja.aplicacao;

import br.edu.umc.g10.loja.dominio.cliente.Endereco;
import java.time.LocalDate;

/** Dados preenchidos no cadastro, pela tela ou pela API, antes de virarem um {@code Cliente}. */
public record NovoCliente(String nome, String cpf, String email, String telefone, LocalDate dataNascimento,
                          String senha, String confirmacaoDaSenha, boolean aceitaComunicacoes, Endereco endereco) {
}
