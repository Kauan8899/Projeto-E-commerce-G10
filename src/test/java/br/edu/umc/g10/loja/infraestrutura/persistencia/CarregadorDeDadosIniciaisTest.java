package br.edu.umc.g10.loja.infraestrutura.persistencia;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.aplicacao.CodificadorDeSenhas;
import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.cliente.Papel;
import br.edu.umc.g10.loja.dominio.cliente.RepositorioDeClientes;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import br.edu.umc.g10.loja.dominio.produto.RepositorioDeProdutos;
import br.edu.umc.g10.loja.dominio.produto.SituacaoDoEstoque;
import java.time.Clock;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;

class CarregadorDeDadosIniciaisTest {

    private final RepositorioDeProdutos produtos = mock(RepositorioDeProdutos.class);
    private final RepositorioDeClientes clientes = mock(RepositorioDeClientes.class);
    private final CodificadorDeSenhas codificador = mock(CodificadorDeSenhas.class);
    private final Clock relogio = Clock.fixed(DadosDeTeste.MOMENTO, ZoneOffset.UTC);

    @Test
    void bancoVazioRecebeOsDezProdutosEOAdministrador() {
        when(codificador.codificar("senhaDoAdmin1")).thenReturn("{bcrypt}hash");

        carregador("admin@g10store.com.br", "senhaDoAdmin1").run(new DefaultApplicationArguments());

        ArgumentCaptor<Produto> produtosGravados = ArgumentCaptor.forClass(Produto.class);
        verify(produtos, times(10)).salvar(produtosGravados.capture());
        assertThat(produtosGravados.getAllValues()).extracting(Produto::sku).doesNotHaveDuplicates();
        assertThat(produtosGravados.getAllValues()).filteredOn(Produto::emPromocao).hasSize(3);
        assertThat(produtosGravados.getAllValues()).extracting(produto -> produto.estoque().situacao())
                .contains(SituacaoDoEstoque.NORMAL, SituacaoDoEstoque.BAIXO, SituacaoDoEstoque.ESGOTADO);

        ArgumentCaptor<Cliente> administrador = ArgumentCaptor.forClass(Cliente.class);
        verify(clientes).salvar(administrador.capture());
        assertThat(administrador.getValue().papel()).isEqualTo(Papel.ADMINISTRADOR);
        assertThat(administrador.getValue().senhaCriptografada()).isEqualTo("{bcrypt}hash");
        assertThat(administrador.getValue().email().endereco()).isEqualTo("admin@g10store.com.br");
    }

    @Test
    void bancoJaPopuladoNaoEhAlterado() {
        when(produtos.contar()).thenReturn(10L);
        when(clientes.existeComEmail(any())).thenReturn(true);

        carregador("admin@g10store.com.br", "senhaDoAdmin1").run(new DefaultApplicationArguments());

        verify(produtos, never()).salvar(any());
        verify(clientes, never()).salvar(any());
    }

    @Test
    void semEmailOuSemSenhaOAdministradorNaoEhCriado() {
        when(produtos.contar()).thenReturn(10L);

        carregador("", "senhaDoAdmin1").run(new DefaultApplicationArguments());
        carregador("admin@g10store.com.br", " ").run(new DefaultApplicationArguments());

        verify(clientes, never()).existeComEmail(any());
        verify(clientes, never()).salvar(any());
    }

    private CarregadorDeDadosIniciais carregador(String email, String senha) {
        return new CarregadorDeDadosIniciais(produtos, clientes, codificador, relogio, email, senha);
    }
}
