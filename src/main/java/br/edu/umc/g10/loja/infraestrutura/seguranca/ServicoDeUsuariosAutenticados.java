package br.edu.umc.g10.loja.infraestrutura.seguranca;

import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import br.edu.umc.g10.loja.dominio.cliente.RepositorioDeClientes;
import br.edu.umc.g10.loja.dominio.compartilhado.RegraDeNegocioVioladaException;
import java.util.Optional;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Ponte entre o Spring Security e os clientes gravados no MongoDB: o login é o e-mail, a senha é o hash BCrypt
 * guardado no cliente e o papel ({@code CLIENTE} ou {@code ADMINISTRADOR}) vira a autoridade {@code ROLE_*}.
 */
@Service
public class ServicoDeUsuariosAutenticados implements UserDetailsService {

    private static final String MENSAGEM_DE_USUARIO_INEXISTENTE = "Usuário não encontrado.";

    private final RepositorioDeClientes clientes;

    public ServicoDeUsuariosAutenticados(RepositorioDeClientes clientes) {
        this.clientes = clientes;
    }

    @Override
    public UserDetails loadUserByUsername(String emailInformado) {
        return buscarCliente(emailInformado)
                .map(ServicoDeUsuariosAutenticados::paraUsuarioDoSpring)
                .orElseThrow(() -> new UsernameNotFoundException(MENSAGEM_DE_USUARIO_INEXISTENTE));
    }

    /** Um e-mail em formato inválido é tratado como usuário inexistente, sem revelar o motivo. */
    private Optional<Cliente> buscarCliente(String emailInformado) {
        try {
            return clientes.buscarPorEmail(new Email(emailInformado));
        } catch (RegraDeNegocioVioladaException emailInvalido) {
            return Optional.empty();
        }
    }

    private static UserDetails paraUsuarioDoSpring(Cliente cliente) {
        return User.withUsername(cliente.email().endereco())
                .password(cliente.senhaCriptografada())
                .roles(cliente.papel().name())
                .disabled(!cliente.ativo())
                .build();
    }
}
