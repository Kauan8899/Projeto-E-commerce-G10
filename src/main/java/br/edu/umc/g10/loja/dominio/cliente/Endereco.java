package br.edu.umc.g10.loja.dominio.cliente;

import br.edu.umc.g10.loja.dominio.compartilhado.Regras;
import java.util.Locale;
import java.util.Set;

/**
 * Endereço de entrega. Relacionamento 1:1 com {@link Cliente}: fica embutido no documento do cliente e
 * é copiado para o pedido, preservando o endereço usado naquela compra.
 *
 * <p>Dez atributos de negócio: destinatário, CEP, logradouro, número, complemento, bairro, cidade, UF,
 * ponto de referência e tipo.</p>
 */
public record Endereco(String destinatario, String cep, String logradouro, String numero, String complemento,
                       String bairro, String cidade, String uf, String pontoDeReferencia, TipoDeEndereco tipo) {

    private static final Set<String> UNIDADES_FEDERATIVAS = Set.of(
            "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA",
            "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO");

    public Endereco {
        destinatario = Regras.textoObrigatorio(destinatario, "o destinatário", 100);
        cep = Regras.obrigatorio(cep, "o CEP").replaceAll("\\D", "");
        Regras.exigir(cep.length() == 8, "O CEP deve ter 8 dígitos.");
        logradouro = Regras.textoObrigatorio(logradouro, "o logradouro", 120);
        numero = Regras.textoObrigatorio(numero, "o número", 10);
        complemento = Regras.textoOpcional(complemento, "complemento", 60);
        bairro = Regras.textoObrigatorio(bairro, "o bairro", 80);
        cidade = Regras.textoObrigatorio(cidade, "a cidade", 80);
        uf = Regras.textoObrigatorio(uf, "a UF", 2).toUpperCase(Locale.ROOT);
        Regras.exigir(UNIDADES_FEDERATIVAS.contains(uf), "Informe uma UF válida.");
        pontoDeReferencia = Regras.textoOpcional(pontoDeReferencia, "ponto de referência", 120);
        Regras.obrigatorio(tipo, "o tipo de endereço");
    }

    /** CEP no formato {@code 00000-000}. */
    public String cepFormatado() {
        return cep.substring(0, 5) + "-" + cep.substring(5);
    }

    /** Endereço em uma linha, usado no checkout, no comprovante e no histórico de pedidos. */
    public String resumo() {
        String numeroComComplemento = String.join(" - ", numero, complemento).replaceFirst(" - $", "");
        return logradouro + ", " + numeroComComplemento + " - " + bairro + ", " + cidade + "/" + uf + " - CEP " + cepFormatado();
    }
}
