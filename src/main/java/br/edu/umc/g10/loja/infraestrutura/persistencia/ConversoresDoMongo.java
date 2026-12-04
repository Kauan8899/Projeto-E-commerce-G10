package br.edu.umc.g10.loja.infraestrutura.persistencia;

import br.edu.umc.g10.loja.dominio.cliente.Cpf;
import br.edu.umc.g10.loja.dominio.cliente.Email;
import br.edu.umc.g10.loja.dominio.cliente.Telefone;
import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.compartilhado.Quantidade;
import java.util.List;
import org.bson.types.Decimal128;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

/**
 * Ensina o Spring Data MongoDB a gravar os objetos de valor do domínio como tipos simples do banco:
 * dinheiro vira {@code Decimal128} (decimal exato) e e-mail, CPF, telefone e quantidade viram texto ou número.
 * Assim o domínio continua sem nenhuma anotação de framework.
 */
public final class ConversoresDoMongo {

    private ConversoresDoMongo() {
    }

    public static MongoCustomConversions todos() {
        return new MongoCustomConversions(List.of(
                new DinheiroParaDecimal(), new DecimalParaDinheiro(),
                new EmailParaTexto(), new TextoParaEmail(),
                new CpfParaTexto(), new TextoParaCpf(),
                new TelefoneParaTexto(), new TextoParaTelefone(),
                new QuantidadeParaNumero(), new NumeroParaQuantidade()));
    }

    @WritingConverter
    static final class DinheiroParaDecimal implements Converter<Dinheiro, Decimal128> {
        @Override
        public Decimal128 convert(Dinheiro dinheiro) {
            return new Decimal128(dinheiro.valor());
        }
    }

    @ReadingConverter
    static final class DecimalParaDinheiro implements Converter<Decimal128, Dinheiro> {
        @Override
        public Dinheiro convert(Decimal128 decimal) {
            return new Dinheiro(decimal.bigDecimalValue());
        }
    }

    @WritingConverter
    static final class EmailParaTexto implements Converter<Email, String> {
        @Override
        public String convert(Email email) {
            return email.endereco();
        }
    }

    @ReadingConverter
    static final class TextoParaEmail implements Converter<String, Email> {
        @Override
        public Email convert(String texto) {
            return new Email(texto);
        }
    }

    @WritingConverter
    static final class CpfParaTexto implements Converter<Cpf, String> {
        @Override
        public String convert(Cpf cpf) {
            return cpf.numero();
        }
    }

    @ReadingConverter
    static final class TextoParaCpf implements Converter<String, Cpf> {
        @Override
        public Cpf convert(String texto) {
            return new Cpf(texto);
        }
    }

    @WritingConverter
    static final class TelefoneParaTexto implements Converter<Telefone, String> {
        @Override
        public String convert(Telefone telefone) {
            return telefone.numero();
        }
    }

    @ReadingConverter
    static final class TextoParaTelefone implements Converter<String, Telefone> {
        @Override
        public Telefone convert(String texto) {
            return new Telefone(texto);
        }
    }

    @WritingConverter
    static final class QuantidadeParaNumero implements Converter<Quantidade, Integer> {
        @Override
        public Integer convert(Quantidade quantidade) {
            return quantidade.valor();
        }
    }

    @ReadingConverter
    static final class NumeroParaQuantidade implements Converter<Integer, Quantidade> {
        @Override
        public Quantidade convert(Integer numero) {
            return new Quantidade(numero);
        }
    }
}
