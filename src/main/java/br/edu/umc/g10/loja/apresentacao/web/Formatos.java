package br.edu.umc.g10.loja.apresentacao.web;

import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Formatação de datas no padrão brasileiro, usada pelas JSPs via EL (ex.: {@code ${Formatos.data(...)}}). */
public final class Formatos {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATA_E_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm");

    private Formatos() {
    }

    public static String data(LocalDate data) {
        return DATA.format(data);
    }

    /** Converte o instante para o fuso da loja antes de formatar. */
    public static String dataEHora(Instant instante) {
        return DATA_E_HORA.format(instante.atZone(Pedido.FUSO_HORARIO_DA_LOJA));
    }
}
