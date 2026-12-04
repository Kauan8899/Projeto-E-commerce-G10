package br.edu.umc.g10.loja.infraestrutura.persistencia;

import br.edu.umc.g10.loja.aplicacao.CodificadorDeSenhas;
import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.cliente.Cpf;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import br.edu.umc.g10.loja.dominio.cliente.Endereco;
import br.edu.umc.g10.loja.dominio.cliente.Papel;
import br.edu.umc.g10.loja.dominio.cliente.RepositorioDeClientes;
import br.edu.umc.g10.loja.dominio.cliente.Telefone;
import br.edu.umc.g10.loja.dominio.cliente.TipoDeEndereco;
import br.edu.umc.g10.loja.dominio.produto.RepositorioDeProdutos;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Popula um banco vazio na primeira subida: os dez produtos de demonstração e o administrador da loja.
 * O e-mail e a senha do administrador vêm das variáveis {@code G10_ADMIN_EMAIL} e {@code G10_ADMIN_SENHA};
 * sem elas, o administrador não é criado.
 */
@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class CarregadorDeDadosIniciais implements ApplicationRunner {

    private static final Logger REGISTRO = LoggerFactory.getLogger(CarregadorDeDadosIniciais.class);
    static final String CPF_DO_ADMINISTRADOR = "11144477735";

    private final RepositorioDeProdutos produtos;
    private final RepositorioDeClientes clientes;
    private final CodificadorDeSenhas codificadorDeSenhas;
    private final Clock relogio;
    private final String emailDoAdministrador;
    private final String senhaDoAdministrador;

    public CarregadorDeDadosIniciais(RepositorioDeProdutos produtos, RepositorioDeClientes clientes,
                                     CodificadorDeSenhas codificadorDeSenhas, Clock relogio,
                                     @Value("${g10.administrador.email:}") String emailDoAdministrador,
                                     @Value("${g10.administrador.senha:}") String senhaDoAdministrador) {
        this.produtos = produtos;
        this.clientes = clientes;
        this.codificadorDeSenhas = codificadorDeSenhas;
        this.relogio = relogio;
        this.emailDoAdministrador = emailDoAdministrador;
        this.senhaDoAdministrador = senhaDoAdministrador;
    }

    @Override
    public void run(ApplicationArguments argumentos) {
        carregarProdutos();
        carregarAdministrador();
    }

    private void carregarProdutos() {
        if (produtos.contar() > 0) {
            return;
        }
        CatalogoDeDemonstracao.produtos(Instant.now(relogio)).forEach(produtos::salvar);
        REGISTRO.info("Catálogo de demonstração criado com 10 produtos.");
    }

    private void carregarAdministrador() {
        if (emailDoAdministrador.isBlank() || senhaDoAdministrador.isBlank()) {
            REGISTRO.warn("G10_ADMIN_EMAIL e G10_ADMIN_SENHA não informados: o administrador não foi criado.");
            return;
        }
        Email email = new Email(emailDoAdministrador);
        if (clientes.existeComEmail(email)) {
            return;
        }
        clientes.salvar(new Cliente(null, "Administrador G10", new Cpf(CPF_DO_ADMINISTRADOR), email,
                new Telefone("1147985000"), LocalDate.of(1990, 1, 1), codificadorDeSenhas.codificar(senhaDoAdministrador),
                Papel.ADMINISTRADOR, true, false, Instant.now(relogio), null, enderecoDaLoja()));
        REGISTRO.info("Administrador {} criado.", email);
    }

    private static Endereco enderecoDaLoja() {
        return new Endereco("G10 Store", "08780911", "Av. Dr. Cândido Xavier de Almeida e Souza", "200", "Sala 10",
                "Centro Cívico", "Mogi das Cruzes", "SP", "Campus da UMC", TipoDeEndereco.COMERCIAL);
    }
}
