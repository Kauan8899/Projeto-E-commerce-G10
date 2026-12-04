package br.edu.umc.g10.loja.aplicacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import br.edu.umc.g10.loja.dominio.cliente.Papel;
import br.edu.umc.g10.loja.dominio.cliente.RepositorioDeClientes;
import br.edu.umc.g10.loja.dominio.compartilhado.DadoDuplicadoException;
import br.edu.umc.g10.loja.dominio.compartilhado.RecursoNaoEncontradoException;
import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ServicoDeClientesTest {

    private final RepositorioDeClientes clientes = mock(RepositorioDeClientes.class);
    private final CodificadorDeSenhas codificador = mock(CodificadorDeSenhas.class);
    private final Clock relogio = Clock.fixed(DadosDeTeste.MOMENTO, Pedido.FUSO_HORARIO_DA_LOJA);
    private final ServicoDeClientes servico = new ServicoDeClientes(clientes, codificador, relogio);

    @BeforeEach
    void prepararDubles() {
        when(clientes.salvar(any())).thenAnswer(chamada -> chamada.getArgument(0, Cliente.class).comId("novo-id"));
        when(codificador.codificar(any())).thenAnswer(chamada -> "{bcrypt}" + chamada.getArgument(0));
    }

    @Test
    void cadastraClienteComSenhaCriptografadaEPapelDeCliente() {
        Cliente cadastrado = servico.cadastrar(novoCliente(LocalDate.of(2000, 5, 10), "senhaForte1", "senhaForte1"));

        assertThat(cadastrado.id()).isEqualTo("novo-id");
        assertThat(cadastrado.email()).isEqualTo(new Email("maria@example.com"));
        assertThat(cadastrado.senhaCriptografada()).isEqualTo("{bcrypt}senhaForte1");
        assertThat(cadastrado.papel()).isEqualTo(Papel.CLIENTE);
        assertThat(cadastrado.ativo()).isTrue();
        assertThat(cadastrado.aceitaComunicacoes()).isTrue();
        assertThat(cadastrado.dataCadastro()).isEqualTo(DadosDeTeste.MOMENTO);
    }

    @Test
    void recusaEmailOuCpfJaCadastrados() {
        when(clientes.existeComEmail(any())).thenReturn(true);
        assertThatThrownBy(() -> servico.cadastrar(novoClienteValido())).isInstanceOf(DadoDuplicadoException.class)
                .hasMessage("Já existe uma conta com este e-mail.");

        when(clientes.existeComEmail(any())).thenReturn(false);
        when(clientes.existeComCpf(any())).thenReturn(true);
        assertThatThrownBy(() -> servico.cadastrar(novoClienteValido())).hasMessage("Já existe uma conta com este CPF.");
        verify(clientes, never()).salvar(any());
    }

    @Test
    void recusaMenorDeIdade() {
        assertThatThrownBy(() -> servico.cadastrar(novoCliente(LocalDate.of(2010, 1, 1), "senhaForte1", "senhaForte1")))
                .hasMessage("É preciso ter 18 anos ou mais para comprar na loja.");
    }

    @Test
    void aplicaAPoliticaDeSenhas() {
        LocalDate nascimento = LocalDate.of(2000, 5, 10);
        assertThatThrownBy(() -> servico.cadastrar(novoCliente(nascimento, "senhaForte1", "outraSenha")))
                .hasMessage("A confirmação não confere com a senha.");
        assertThatThrownBy(() -> servico.cadastrar(novoCliente(nascimento, "curta", "curta")))
                .hasMessage("A senha deve ter pelo menos 8 caracteres.");
        String longa = "x".repeat(73);
        assertThatThrownBy(() -> servico.cadastrar(novoCliente(nascimento, longa, longa)))
                .hasMessage("A senha deve ter no máximo 72 caracteres.");
        assertThatThrownBy(() -> servico.cadastrar(novoCliente(nascimento, null, null))).hasMessage("Informe a senha.");
    }

    @Test
    void buscaPorEmailOuIdentificador() {
        Cliente cliente = DadosDeTeste.cliente();
        when(clientes.buscarPorEmail(cliente.email())).thenReturn(Optional.of(cliente));
        when(clientes.buscarPorId("cliente-1")).thenReturn(Optional.of(cliente));

        assertThat(servico.buscarPorEmail("MARIA@example.com")).isEqualTo(cliente);
        assertThat(servico.buscarPorId("cliente-1")).isEqualTo(cliente);
        assertThatThrownBy(() -> servico.buscarPorEmail("outro@example.com"))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> servico.buscarPorId("inexistente")).hasMessage("Cliente não encontrado.");
    }

    @Test
    void alteraASenhaQuandoASenhaAtualConfere() {
        Cliente cliente = DadosDeTeste.cliente();
        when(clientes.buscarPorEmail(cliente.email())).thenReturn(Optional.of(cliente));
        when(codificador.confere("senhaAtual1", cliente.senhaCriptografada())).thenReturn(true);

        servico.alterarSenha("maria@example.com", "senhaAtual1", "novaSenha1", "novaSenha1");

        ArgumentCaptor<Cliente> gravado = ArgumentCaptor.forClass(Cliente.class);
        verify(clientes).salvar(gravado.capture());
        assertThat(gravado.getValue().senhaCriptografada()).isEqualTo("{bcrypt}novaSenha1");
    }

    @Test
    void naoAlteraASenhaQuandoASenhaAtualNaoConfere() {
        Cliente cliente = DadosDeTeste.cliente();
        when(clientes.buscarPorEmail(cliente.email())).thenReturn(Optional.of(cliente));

        assertThatThrownBy(() -> servico.alterarSenha("maria@example.com", "errada", "novaSenha1", "novaSenha1"))
                .hasMessage("A senha atual não confere.");
        verify(clientes, never()).salvar(any());
    }

    @Test
    void registraOMomentoDoUltimoAcesso() {
        Cliente cliente = DadosDeTeste.cliente();
        when(clientes.buscarPorEmail(cliente.email())).thenReturn(Optional.of(cliente));

        servico.registrarAcesso("maria@example.com");

        ArgumentCaptor<Cliente> gravado = ArgumentCaptor.forClass(Cliente.class);
        verify(clientes).salvar(gravado.capture());
        assertThat(gravado.getValue().dataUltimoAcesso()).isEqualTo(DadosDeTeste.MOMENTO);
    }

    private static NovoCliente novoClienteValido() {
        return novoCliente(LocalDate.of(2000, 5, 10), "senhaForte1", "senhaForte1");
    }

    private static NovoCliente novoCliente(LocalDate nascimento, String senha, String confirmacao) {
        return new NovoCliente("Maria Silva", DadosDeTeste.CPF_VALIDO, "maria@example.com", "11987654321", nascimento,
                senha, confirmacao, true, DadosDeTeste.endereco());
    }
}
