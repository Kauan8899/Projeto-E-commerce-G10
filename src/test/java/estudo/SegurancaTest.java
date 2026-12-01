package estudo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import seguranca.*;

class SegurancaTest {

    @Test
    @DisplayName("Hash aceita a senha correta e recusa uma diferente")
    void senha() throws Exception {
        // Arrange
        String hash = Senhas.criar("exemplo de teste");
        // Act
        boolean correta = Senhas.conferir("exemplo de teste", hash);
        boolean incorreta = Senhas.conferir("outra", hash);
        // Assert
        assertTrue(correta);
        assertFalse(incorreta);
    }

    @Test
    @DisplayName("Hashes da mesma senha usam sais distintos")
    void sal() throws Exception {
        // Arrange
        String senha = "exemplo de teste";
        // Act
        String a = Senhas.criar(senha);
        String b = Senhas.criar(senha);
        // Assert
        assertNotEquals(a, b);
    }

    @Test
    @DisplayName("Hash inválido falha com segurança")
    void invalido() throws Exception {
        // Arrange
        String hash = "inválido";
        // Act
        boolean aceita = Senhas.conferir("senha", hash);
        // Assert
        assertFalse(aceita);
    }

    @Test
    @DisplayName("Escape protege texto e atributos HTML")
    void texto() throws Exception {
        // Arrange
        String entrada = "<>&\"'";
        // Act
        String saida = Html.escapar(entrada);
        // Assert
        assertEquals("&lt;&gt;&amp;&quot;&#39;", saida);
    }
}
