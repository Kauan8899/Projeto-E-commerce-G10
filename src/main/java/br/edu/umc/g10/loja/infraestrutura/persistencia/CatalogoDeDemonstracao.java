package br.edu.umc.g10.loja.infraestrutura.persistencia;

import br.edu.umc.g10.loja.dominio.compartilhado.Dinheiro;
import br.edu.umc.g10.loja.dominio.produto.Categoria;
import br.edu.umc.g10.loja.dominio.produto.Estoque;
import br.edu.umc.g10.loja.dominio.produto.Produto;
import java.time.Instant;
import java.util.List;

/** Dez produtos fictícios (marcas inventadas) usados para popular um banco vazio. */
final class CatalogoDeDemonstracao {

    private static final int CAPACIDADE_MAXIMA = 50;

    private CatalogoDeDemonstracao() {
    }

    static List<Produto> produtos(Instant agora) {
        return List.of(
                produto("MOU-001", "Mouse gamer", "Mouse óptico USB com 6 botões e iluminação RGB", Categoria.PERIFERICOS,
                        "Vortex", "VX-200", "89.90", "79.90", 85, 12, "mouse.png", 10, 3, "A-01", agora),
                produto("TEC-001", "Teclado mecânico", "Teclado mecânico compacto com switches azuis", Categoria.PERIFERICOS,
                        "Vortex", "VK-60", "199.90", null, 650, 12, "teclado.png", 5, 2, "A-02", agora),
                produto("HEA-001", "Headset", "Fone com microfone e som estéreo", Categoria.AUDIO,
                        "Sonora", "SH-7", "129.90", null, 280, 12, "headset.png", 8, 2, "B-01", agora),
                produto("CON-001", "Controle", "Controle de jogo USB com vibração", Categoria.PERIFERICOS,
                        "Orbit", "OC-1", "149.00", "129.00", 210, 6, "controle.png", 3, 3, "A-03", agora),
                produto("CAD-001", "Cadeira", "Cadeira para escritório com ajuste de altura", Categoria.MOVEIS,
                        "Ergon", "Flex Pro", "799.00", null, 15000, 24, "cadeira.png", 2, 1, "D-01", agora),
                produto("MON-001", "Monitor", "Monitor para jogos de 24 polegadas e 144 Hz", Categoria.MONITORES,
                        "Visio", "V24-144", "899.00", "849.00", 3500, 36, "monitor.png", 4, 1, "C-01", agora),
                produto("MIC-001", "Microfone", "Microfone de mesa USB com tripé", Categoria.AUDIO,
                        "Sonora", "SM-USB", "99.90", null, 400, 12, "microfone.png", 6, 2, "B-02", agora),
                produto("MPD-001", "Mousepad", "Mousepad de tecido tamanho grande", Categoria.PERIFERICOS,
                        "Vortex", "VP-XL", "39.90", null, 300, 3, "mousepad.png", 12, 3, "A-04", agora),
                produto("SSD-001", "SSD 1 TB", "Armazenamento de estado sólido NVMe", Categoria.ARMAZENAMENTO,
                        "Nexa", "NX-1T", "249.00", null, 50, 60, "ssd.png", 7, 2, "E-01", agora),
                produto("WEB-001", "Webcam", "Câmera Full HD para videochamadas", Categoria.VIDEO,
                        "Visio", "VC-1080", "159.90", null, 120, 12, "webcam.png", 0, 2, "C-02", agora));
    }

    private static Produto produto(String sku, String nome, String descricao, Categoria categoria, String marca,
                                   String modelo, String preco, String precoPromocional, int pesoEmGramas,
                                   int garantiaEmMeses, String imagem, int quantidade, int quantidadeMinima,
                                   String corredor, Instant agora) {
        Dinheiro valor = Dinheiro.de(preco);
        Estoque estoque = new Estoque(quantidade, 0, quantidadeMinima, CAPACIDADE_MAXIMA,
                "Corredor " + corredor, "LOTE-2026-11", valor.percentual(55), null, agora, null);
        Dinheiro promocao = precoPromocional == null ? null : Dinheiro.de(precoPromocional);
        return new Produto(null, sku, nome, descricao, categoria, marca, modelo, valor, promocao, pesoEmGramas,
                garantiaEmMeses, imagem, true, agora, estoque);
    }
}
