package br.edu.umc.g10.loja.aplicacao;

import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.cliente.Cpf;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import br.edu.umc.g10.loja.dominio.cliente.Papel;
import br.edu.umc.g10.loja.dominio.cliente.RepositorioDeClientes;
import br.edu.umc.g10.loja.dominio.cliente.Telefone;
import br.edu.umc.g10.loja.dominio.compartilhado.DadoDuplicadoException;
import br.edu.umc.g10.loja.dominio.compartilhado.RecursoNaoEncontradoException;
import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

/** Casos de uso do cliente: cadastro, consulta, troca de senha e registro do último acesso. */
@Service
public class ServicoDeClientes {

    public static final int IDADE_MINIMA = 18;

    private final RepositorioDeClientes clientes;
    private final CodificadorDeSenhas codificadorDeSenhas;
    private final Clock relogio;

    public ServicoDeClientes(RepositorioDeClientes clientes, CodificadorDeSenhas codificadorDeSenhas, Clock relogio) {
        this.clientes = clientes;
        this.codificadorDeSenhas = codificadorDeSenhas;
        this.relogio = relogio;
    }

    /** Valida os dados, impede e-mail ou CPF repetidos e grava a senha criptografada. */
    public Cliente cadastrar(NovoCliente dados) {
        Email email = new Email(dados.email());
        Cpf cpf = new Cpf(dados.cpf());
        PoliticaDeSenhas.validar(dados.senha(), dados.confirmacaoDaSenha());
        recusarSeExistir(clientes.existeComEmail(email), "Já existe uma conta com este e-mail.");
        recusarSeExistir(clientes.existeComCpf(cpf), "Já existe uma conta com este CPF.");
        Cliente cliente = new Cliente(null, dados.nome(), cpf, email, new Telefone(dados.telefone()),
                dados.dataNascimento(), codificadorDeSenhas.codificar(dados.senha()), Papel.CLIENTE, true,
                dados.aceitaComunicacoes(), Instant.now(relogio), null, dados.endereco());
        Regras.exigir(cliente.idadeEm(LocalDate.now(relogio)) >= IDADE_MINIMA,
                "É preciso ter 18 anos ou mais para comprar na loja.");
        return clientes.salvar(cliente);
    }

    public Cliente buscarPorEmail(String email) {
        return clientes.buscarPorEmail(new Email(email))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
    }

    public Cliente buscarPorId(String id) {
        return clientes.buscarPorId(id).orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado."));
    }

    /** Troca a senha depois de conferir a senha atual. */
    public void alterarSenha(String email, String senhaAtual, String novaSenha, String confirmacao) {
        PoliticaDeSenhas.validar(novaSenha, confirmacao);
        Cliente cliente = buscarPorEmail(email);
        Regras.exigir(codificadorDeSenhas.confere(senhaAtual, cliente.senhaCriptografada()), "A senha atual não confere.");
        clientes.salvar(cliente.comSenha(codificadorDeSenhas.codificar(novaSenha)));
    }

    /** Guarda a data do último acesso; chamado pelo Spring Security após um login bem-sucedido. */
    public void registrarAcesso(String email) {
        Cliente cliente = buscarPorEmail(email);
        clientes.salvar(cliente.registrarAcesso(Instant.now(relogio)));
    }

    private static void recusarSeExistir(boolean jaExiste, String mensagem) {
        if (jaExiste) {
            throw new DadoDuplicadoException(mensagem);
        }
    }
}
