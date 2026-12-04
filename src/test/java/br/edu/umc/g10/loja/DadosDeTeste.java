package br.edu.umc.g10.loja;

import br.edu.umc.g10.loja.dominio.cliente.Cliente;
import br.edu.umc.g10.loja.dominio.cliente.Cpf;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import br.edu.umc.g10.loja.dominio.cliente.Endereco;
import br.edu.umc.g10.loja.dominio.cliente.Papel;
import br.edu.umc.g10.loja.dominio.cliente.Telefone;
import br.edu.umc.g10.loja.dominio.cliente.TipoDeEndereco;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.produto.Categoria;
import br.edu.umc.g10.loja.dominio.produto.Estoque;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import java.time.Instant;
import java.time.LocalDate;

/** Objetos de domínio prontos para os testes, com valores fictícios e válidos. */
public final class DadosDeTeste {

    public static final Instant MOMENTO = Instant.parse("2026-12-03T15:00:00Z");
    public static final String CPF_VALIDO = "529.982.247-25";
    public static final String OUTRO_CPF_VALIDO = "111.444.777-35";

    private DadosDeTeste() {
    }

    public static Endereco endereco() {
        return new Endereco("Maria Silva", "08780-911", "Av. Dr. Cândido X. de Almeida Souza", "200", "Bloco 2",
                "Centro Cívico", "Mogi das Cruzes", "SP", "Próximo à UMC", TipoDeEndereco.RESIDENCIAL);
    }

    public static Cliente cliente() {
        return new Cliente("cliente-1", "Maria Silva", new Cpf(CPF_VALIDO), new Email("maria@example.com"),
                new Telefone("11987654321"), LocalDate.of(2000, 5, 10), "{bcrypt}hash", Papel.CLIENTE, true, true,
                MOMENTO, null, endereco());
    }

    public static Cliente administrador() {
        return new Cliente("admin-1", "Administrador G10", new Cpf(OUTRO_CPF_VALIDO), new Email("admin@example.com"),
                new Telefone("1147985000"), LocalDate.of(1990, 1, 1), "{bcrypt}hash", Papel.ADMINISTRADOR, true, false,
                MOMENTO, null, endereco());
    }

    public static Estoque estoque(int quantidadeDisponivel) {
        return new Estoque(quantidadeDisponivel, 0, 2, 50, "Corredor A - Prateleira 1", "LOTE-2026-01",
                Dinheiro.de("50.00"), null, MOMENTO, null);
    }

    public static Produto produto() {
        return produto("produto-1", "Mouse gamer", "89.90", null, 10);
    }

    public static Produto produto(String id, String nome, String preco, String precoPromocional, int estoque) {
        Dinheiro promocao = precoPromocional == null ? null : Dinheiro.de(precoPromocional);
        return new Produto(id, "SKU-" + id.toUpperCase(), nome, "Descrição de " + nome, Categoria.PERIFERICOS,
                "Marca G10", "Modelo X", Dinheiro.de(preco), promocao, 120, 12, "mouse.png", true, MOMENTO,
                estoque(estoque));
    }
}
