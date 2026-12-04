package br.edu.umc.g10.loja.apresentacao.web;

import br.edu.umc.g10.loja.aplicacao.ServicoDeCarrinho;
import br.edu.umc.g10.loja.aplicacao.ServicoDeCompra;
import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import br.edu.umc.g10.loja.dominio.entrega.AdicionalDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.ModalidadeDeEntrega;
import br.edu.umc.g10.loja.dominio.entrega.SelecaoDeEntrega;
import java.security.Principal;
import java.util.Objects;
import java.util.Set;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Tela do carrinho. Cada botão vira um comando do carrinho (padrão Command, executado pelo
 * {@link ServicoDeCarrinho}); a escolha de entrega define a fábrica de frete e os decorators aplicados.
 */
@Controller
@RequestMapping("/carrinho")
public class CarrinhoController {

    private static final String TELA_DO_CARRINHO = "/carrinho";

    private final SessaoDeCompra sessao;
    private final ServicoDeCarrinho servicoDeCarrinho;
    private final ServicoDeCompra servicoDeCompra;

    public CarrinhoController(SessaoDeCompra sessao, ServicoDeCarrinho servicoDeCarrinho,
                              ServicoDeCompra servicoDeCompra) {
        this.sessao = sessao;
        this.servicoDeCarrinho = servicoDeCarrinho;
        this.servicoDeCompra = servicoDeCompra;
    }

    @GetMapping
    public String exibir(Principal usuario, Model modelo) {
        Carrinho carrinho = sessao.carrinho();
        modelo.addAttribute("carrinho", carrinho);
        modelo.addAttribute("entrega", sessao.entrega());
        modelo.addAttribute("modalidades", ModalidadeDeEntrega.values());
        modelo.addAttribute("adicionais", AdicionalDeEntrega.values());
        if (!carrinho.estaVazio()) {
            modelo.addAttribute("previa", servicoDeCompra.previsualizar(usuario.getName(), carrinho, sessao.entrega()));
        }
        return "carrinho";
    }

    @PostMapping("/adicionar")
    public String adicionar(@RequestParam String produtoId, RedirectAttributes avisos) {
        return AcaoDaTela.executarEVoltarPara(TELA_DO_CARRINHO, avisos,
                () -> sessao.guardarCarrinho(servicoDeCarrinho.adicionar(sessao.carrinho(), produtoId)));
    }

    @PostMapping("/alterar")
    public String alterarQuantidade(@RequestParam String produtoId, @RequestParam int quantidade,
                                    RedirectAttributes avisos) {
        return AcaoDaTela.executarEVoltarPara(TELA_DO_CARRINHO, avisos, () -> sessao.guardarCarrinho(
                servicoDeCarrinho.alterarQuantidade(sessao.carrinho(), produtoId, quantidade)));
    }

    @PostMapping("/remover")
    public String remover(@RequestParam String produtoId, RedirectAttributes avisos) {
        return AcaoDaTela.executarEVoltarPara(TELA_DO_CARRINHO, avisos,
                () -> sessao.guardarCarrinho(servicoDeCarrinho.remover(sessao.carrinho(), produtoId)));
    }

    @PostMapping("/entrega")
    public String escolherEntrega(@RequestParam ModalidadeDeEntrega modalidade,
                                  @RequestParam(required = false) Set<AdicionalDeEntrega> adicionais) {
        sessao.escolherEntrega(new SelecaoDeEntrega(modalidade, Objects.requireNonNullElse(adicionais, Set.of())));
        return "redirect:" + TELA_DO_CARRINHO;
    }
}
