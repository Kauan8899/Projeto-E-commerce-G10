package br.edu.umc.g10.loja.apresentacao.web;

import br.edu.umc.g10.loja.aplicacao.NovoCliente;
import br.edu.umc.g10.loja.dominio.cliente.Endereco;
import br.edu.umc.g10.loja.dominio.cliente.TipoDeEndereco;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Campos da tela de cadastro, preenchidos pelo Spring a partir do formulário. Se o cadastro for recusado, o
 * mesmo objeto volta para a tela para que o cliente não precise digitar tudo de novo (as senhas não voltam).
 */
public record FormularioDeCadastro(String nome, String cpf, String email, String telefone,
                                   @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dataNascimento,
                                   String senha, String confirmacaoDaSenha, Boolean aceitaComunicacoes,
                                   String destinatario, String cep, String logradouro, String numero,
                                   String complemento, String bairro, String cidade, String uf,
                                   String pontoDeReferencia, TipoDeEndereco tipoDeEndereco) {

    public static FormularioDeCadastro vazio() {
        return new FormularioDeCadastro(null, null, null, null, null, null, null, false, null, null, null, null,
                null, null, null, null, null, TipoDeEndereco.RESIDENCIAL);
    }

    public NovoCliente paraNovoCliente() {
        Endereco endereco = new Endereco(destinatario, cep, logradouro, numero, complemento, bairro, cidade, uf,
                pontoDeReferencia, tipoDeEndereco);
        return new NovoCliente(nome, cpf, email, telefone, dataNascimento, senha, confirmacaoDaSenha,
                Boolean.TRUE.equals(aceitaComunicacoes), endereco);
    }
}
