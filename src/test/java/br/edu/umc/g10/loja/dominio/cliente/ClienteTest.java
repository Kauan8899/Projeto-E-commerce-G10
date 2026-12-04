package br.edu.umc.g10.loja.dominio.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.DadosDeTeste;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ClienteTest {

    private final Cliente cliente = DadosDeTeste.cliente();

    @Test
    void alteracoesDevolvemNovasInstanciasSemModificarAOriginal() {
        Instant acesso = Instant.parse("2026-12-04T10:00:00Z");

        assertThat(cliente.comId("novo").id()).isEqualTo("novo");
        assertThat(cliente.comSenha("{bcrypt}nova").senhaCriptografada()).isEqualTo("{bcrypt}nova");
        assertThat(cliente.registrarAcesso(acesso).dataUltimoAcesso()).isEqualTo(acesso);
        assertThat(cliente.id()).isEqualTo("cliente-1");
        assertThat(cliente.dataUltimoAcesso()).isNull();
    }

    @Test
    void calculaAIdadeNaDataInformada() {
        assertThat(cliente.idadeEm(LocalDate.of(2026, 5, 9))).isEqualTo(25);
        assertThat(cliente.idadeEm(LocalDate.of(2026, 5, 10))).isEqualTo(26);
    }

    @Test
    void identificaOAdministrador() {
        assertThat(cliente.ehAdministrador()).isFalse();
        assertThat(DadosDeTeste.administrador().ehAdministrador()).isTrue();
    }

    @Test
    void recusaClienteSemNome() {
        assertThatThrownBy(() -> new Cliente(null, " ", cliente.cpf(), cliente.email(), cliente.telefone(),
                cliente.dataNascimento(), "hash", Papel.CLIENTE, true, false, DadosDeTeste.MOMENTO, null,
                cliente.endereco())).hasMessage("Informe o nome.");
    }
}
