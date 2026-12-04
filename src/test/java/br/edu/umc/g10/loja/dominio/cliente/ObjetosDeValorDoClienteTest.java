package br.edu.umc.g10.loja.dominio.cliente;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.edu.umc.g10.loja.DadosDeTeste;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ObjetosDeValorDoClienteTest {

    @Test
    void emailEhNormalizadoEmMinusculas() {
        assertThat(new Email("  Maria@Example.COM ")).hasToString("maria@example.com");
    }

    @Test
    void emailInvalidoOuLongoDemaisEhRecusado() {
        assertThatThrownBy(() -> new Email("maria.example.com")).hasMessage("Informe um e-mail válido.");
        assertThatThrownBy(() -> new Email("a".repeat(250) + "@x.com")).hasMessageContaining("254");
    }

    @Test
    void cpfValidoEhGuardadoSemMascaraEExibidoFormatado() {
        Cpf cpf = new Cpf(DadosDeTeste.CPF_VALIDO);

        assertThat(cpf.numero()).isEqualTo("52998224725");
        assertThat(cpf).hasToString("529.982.247-25");
    }

    @ParameterizedTest
    @ValueSource(strings = {"52998224715", "52998224726", "11111111111"})
    void cpfComDigitoVerificadorErradoOuRepetidoEhRecusado(String numero) {
        assertThatThrownBy(() -> new Cpf(numero)).hasMessage("CPF inválido.");
    }

    @Test
    void cpfComQuantidadeErradaDeDigitosEhRecusado() {
        assertThatThrownBy(() -> new Cpf("123.456")).hasMessage("O CPF deve ter 11 dígitos.");
    }

    @Test
    void telefoneCelularEFixoSaoFormatados() {
        assertThat(new Telefone("(11) 98765-4321")).hasToString("(11) 98765-4321");
        assertThat(new Telefone("1134567890").formatado()).isEqualTo("(11) 3456-7890");
        assertThatThrownBy(() -> new Telefone("12345")).hasMessageContaining("DDD");
    }

    @Test
    void enderecoNormalizaCepEUfEMontaOResumo() {
        Endereco endereco = DadosDeTeste.endereco();

        assertThat(endereco.cep()).isEqualTo("08780911");
        assertThat(endereco.cepFormatado()).isEqualTo("08780-911");
        assertThat(endereco.resumo())
                .isEqualTo("Av. Dr. Cândido X. de Almeida Souza, 200 - Bloco 2 - Centro Cívico, Mogi das Cruzes/SP - CEP 08780-911");
        assertThat(endereco.tipo().getDescricao()).isEqualTo("Residencial");
    }

    @Test
    void enderecoSemComplementoOmiteOSeparador() {
        Endereco endereco = new Endereco("João", "01001000", "Praça da Sé", "1", null, "Sé", "São Paulo", "sp",
                null, TipoDeEndereco.COMERCIAL);

        assertThat(endereco.complemento()).isEmpty();
        assertThat(endereco.pontoDeReferencia()).isEmpty();
        assertThat(endereco.resumo()).isEqualTo("Praça da Sé, 1 - Sé, São Paulo/SP - CEP 01001-000");
    }

    @Test
    void enderecoRecusaCepOuUfInvalidos() {
        assertThatThrownBy(() -> new Endereco("João", "123", "Rua", "1", "", "Bairro", "Cidade", "SP", "",
                TipoDeEndereco.RESIDENCIAL)).hasMessage("O CEP deve ter 8 dígitos.");
        assertThatThrownBy(() -> new Endereco("João", "01001000", "Rua", "1", "", "Bairro", "Cidade", "XX", "",
                TipoDeEndereco.RESIDENCIAL)).hasMessage("Informe uma UF válida.");
    }
}
