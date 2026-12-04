package br.edu.umc.g10.loja.dominio.compartilhado;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class RegrasTest {

    @Test
    void exigirNaoFazNadaQuandoACondicaoEhVerdadeira() {
        assertThatCode(() -> Regras.exigir(true, "erro")).doesNotThrowAnyException();
    }

    @Test
    void exigirLancaRegraVioladaComAMensagemQuandoACondicaoEhFalsa() {
        assertThatThrownBy(() -> Regras.exigir(false, "Mensagem para o usuário."))
                .isInstanceOf(RegraDeNegocioVioladaException.class)
                .hasMessage("Mensagem para o usuário.");
    }

    @Test
    void obrigatorioDevolveOValorOuRecusaNulo() {
        assertThat(Regras.obrigatorio("valor", "o campo")).isEqualTo("valor");
        assertThatThrownBy(() -> Regras.obrigatorio(null, "o campo")).hasMessage("Informe o campo.");
    }

    @Test
    void textoObrigatorioRemoveEspacosERecusaNuloVazioOuLongo() {
        assertThat(Regras.textoObrigatorio("  Maria  ", "o nome", 10)).isEqualTo("Maria");
        assertThatThrownBy(() -> Regras.textoObrigatorio(null, "o nome", 10)).hasMessage("Informe o nome.");
        assertThatThrownBy(() -> Regras.textoObrigatorio("   ", "o nome", 10)).hasMessage("Informe o nome.");
        assertThatThrownBy(() -> Regras.textoObrigatorio("Maria Silva Souza", "o nome", 10))
                .hasMessage("O campo o nome aceita no máximo 10 caracteres.");
    }

    @Test
    void textoOpcionalTransformaNuloEmVazioEMantemOLimite() {
        assertThat(Regras.textoOpcional(null, "complemento", 5)).isEmpty();
        assertThat(Regras.textoOpcional(" Apto ", "complemento", 5)).isEqualTo("Apto");
        assertThatThrownBy(() -> Regras.textoOpcional("Apartamento", "complemento", 5))
                .isInstanceOf(RegraDeNegocioVioladaException.class);
    }

    @Test
    void excecoesDoDominioPreservamAMensagem() {
        assertThat(new DadoDuplicadoException("Duplicado.")).isInstanceOf(RegraDeNegocioVioladaException.class)
                .hasMessage("Duplicado.");
        assertThat(new RecursoNaoEncontradoException("Não encontrado.")).hasMessage("Não encontrado.");
    }
}
