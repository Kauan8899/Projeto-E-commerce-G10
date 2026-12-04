package br.edu.umc.g10.loja.apresentacao.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class FormatosTest {

    @Test
    void formataDatasNoPadraoBrasileiroENoFusoDaLoja() {
        assertThat(Formatos.data(LocalDate.of(2026, 12, 3))).isEqualTo("03/12/2026");
        assertThat(Formatos.dataEHora(Instant.parse("2026-12-03T15:30:00Z"))).isEqualTo("03/12/2026 às 12:30");
    }
}
