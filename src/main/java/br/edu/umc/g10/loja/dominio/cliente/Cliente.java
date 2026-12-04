package br.edu.umc.g10.loja.dominio.cliente;

import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;

/**
 * Cliente da loja. Relacionamentos: 1:1 com {@link Endereco} (embutido) e 1:n com pedidos
 * (cada pedido guarda o {@code clienteId}).
 *
 * <p>Doze atributos de negócio, sem contar o identificador: nome, CPF, e-mail, telefone, data de nascimento,
 * senha criptografada, papel, ativo, aceita comunicações, data de cadastro, data do último acesso e endereço.</p>
 *
 * <p>É imutável: cada alteração devolve uma nova instância, o que evita estados inconsistentes.</p>
 */
public record Cliente(String id, String nome, Cpf cpf, Email email, Telefone telefone, LocalDate dataNascimento,
                      String senhaCriptografada, Papel papel, boolean ativo, boolean aceitaComunicacoes,
                      Instant dataCadastro, Instant dataUltimoAcesso, Endereco endereco) {

    public Cliente {
        nome = Regras.textoObrigatorio(nome, "o nome", 100);
        Regras.obrigatorio(cpf, "o CPF");
        Regras.obrigatorio(email, "o e-mail");
        Regras.obrigatorio(telefone, "o telefone");
        Regras.obrigatorio(dataNascimento, "a data de nascimento");
        Regras.textoObrigatorio(senhaCriptografada, "a senha", 255);
        Regras.obrigatorio(papel, "o papel");
        Regras.obrigatorio(dataCadastro, "a data de cadastro");
        Regras.obrigatorio(endereco, "o endereço");
    }

    public Cliente comId(String novoId) {
        return new Cliente(novoId, nome, cpf, email, telefone, dataNascimento, senhaCriptografada, papel, ativo,
                aceitaComunicacoes, dataCadastro, dataUltimoAcesso, endereco);
    }

    public Cliente comSenha(String novaSenhaCriptografada) {
        return new Cliente(id, nome, cpf, email, telefone, dataNascimento, novaSenhaCriptografada, papel, ativo,
                aceitaComunicacoes, dataCadastro, dataUltimoAcesso, endereco);
    }

    public Cliente registrarAcesso(Instant momentoDoAcesso) {
        return new Cliente(id, nome, cpf, email, telefone, dataNascimento, senhaCriptografada, papel, ativo,
                aceitaComunicacoes, dataCadastro, momentoDoAcesso, endereco);
    }

    public int idadeEm(LocalDate data) {
        return Period.between(dataNascimento, data).getYears();
    }

    public boolean ehAdministrador() {
        return papel == Papel.ADMINISTRADOR;
    }
}
