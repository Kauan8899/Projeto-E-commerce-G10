package br.edu.umc.g10.loja.infraestrutura.seguranca;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import br.edu.umc.g10.loja.DadosDeTeste;
import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import br.edu.umc.g10.loja.dominio.cliente.RepositorioDeClientes;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class ServicoDeUsuariosAutenticadosTest {

    private final RepositorioDeClientes clientes = mock(RepositorioDeClientes.class);
    private final ServicoDeUsuariosAutenticados servico = new ServicoDeUsuariosAutenticados(clientes);

    @Test
    void transformaOClienteEmUsuarioComEmailSenhaEPapel() {
        when(clientes.buscarPorEmail(new Email("maria@example.com"))).thenReturn(Optional.of(DadosDeTeste.cliente()));

        UserDetails usuario = servico.loadUserByUsername("Maria@Example.com");

        assertThat(usuario.getUsername()).isEqualTo("maria@example.com");
        assertThat(usuario.getPassword()).isEqualTo("{bcrypt}hash");
        assertThat(usuario.getAuthorities()).extracting(GrantedAuthority::getAuthority).containsExactly("ROLE_CLIENTE");
        assertThat(usuario.isEnabled()).isTrue();
    }

    @Test
    void administradorRecebeOPapelDeAdministrador() {
        when(clientes.buscarPorEmail(new Email("admin@example.com")))
                .thenReturn(Optional.of(DadosDeTeste.administrador()));

        UserDetails usuario = servico.loadUserByUsername("admin@example.com");

        assertThat(usuario.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_ADMINISTRADOR");
    }

    @Test
    void clienteDesativadoNaoConsegueEntrar() {
        Cliente maria = DadosDeTeste.cliente();
        Cliente desativado = new Cliente(maria.id(), maria.nome(), maria.cpf(), maria.email(), maria.telefone(),
                maria.dataNascimento(), maria.senhaCriptografada(), maria.papel(), false, maria.aceitaComunicacoes(),
                maria.dataCadastro(), maria.dataUltimoAcesso(), maria.endereco());
        when(clientes.buscarPorEmail(new Email("maria@example.com"))).thenReturn(Optional.of(desativado));

        assertThat(servico.loadUserByUsername("maria@example.com").isEnabled()).isFalse();
    }

    @Test
    void emailSemCadastroGeraUsuarioNaoEncontrado() {
        when(clientes.buscarPorEmail(new Email("ninguem@example.com"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servico.loadUserByUsername("ninguem@example.com"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Usuário não encontrado.");
    }

    @Test
    void emailEmFormatoInvalidoGeraUsuarioNaoEncontradoSemConsultarOBanco() {
        assertThatThrownBy(() -> servico.loadUserByUsername("sem-arroba"))
                .isInstanceOf(UsernameNotFoundException.class);
        verifyNoInteractions(clientes);
    }
}
