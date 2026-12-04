package br.edu.umc.g10.loja.apresentacao.web;

import br.edu.umc.g10.loja.aplicacao.ServicoDeCatalogo;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Página inicial: vitrine de produtos com busca e paginação. Aberta a visitantes. */
@Controller
public class CatalogoController {

    static final int PRODUTOS_POR_PAGINA = 12;

    private final ServicoDeCatalogo catalogo;

    public CatalogoController(ServicoDeCatalogo catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping("/")
    public String exibir(@RequestParam(defaultValue = "") String busca, @RequestParam(defaultValue = "0") int pagina,
                         Model modelo) {
        modelo.addAttribute("busca", busca);
        modelo.addAttribute("pagina", catalogo.buscar(busca, Math.max(pagina, 0), PRODUTOS_POR_PAGINA));
        return "catalogo";
    }
}
