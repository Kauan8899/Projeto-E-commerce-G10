package br.edu.umc.g10.loja.apresentacao.web;

import br.edu.umc.g10.loja.aplicacao.ServicoDeCompra;
import br.edu.umc.g10.loja.dominio.compartilhado.RegraDeNegocioVioladaException;
import br.edu.umc.g10.loja.dominio.pedido.Pagamento;
import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Revisão final do pedido (endereço, prazo, valores e PIX) e confirmação da compra. */
@Controller
@RequestMapping("/checkout")
public class CheckoutController {

    private final SessaoDeCompra sessao;
    private final ServicoDeCompra servicoDeCompra;

    public CheckoutController(SessaoDeCompra sessao, ServicoDeCompra servicoDeCompra) {
        this.sessao = sessao;
        this.servicoDeCompra = servicoDeCompra;
    }

    @GetMapping
    public String exibir(Principal usuario, Model modelo) {
        if (sessao.carrinho().estaVazio()) {
            return "redirect:/carrinho";
        }
        modelo.addAttribute("previa", servicoDeCompra.previsualizar(usuario.getName(), sessao.carrinho(),
                sessao.entrega()));
        modelo.addAttribute("chavePix", Pagamento.CHAVE_PIX_DA_LOJA);
        return "checkout";
    }

    @PostMapping
    public String finalizar(@RequestParam(defaultValue = "") String observacoes, Principal usuario,
                            RedirectAttributes avisos) {
        try {
            Pedido pedido = servicoDeCompra.finalizar(usuario.getName(), sessao.carrinho(), sessao.entrega(),
                    observacoes);
            sessao.encerrarCompra();
            return "redirect:/pedidos/" + pedido.id() + "?confirmado";
        } catch (RegraDeNegocioVioladaException compraRecusada) {
            avisos.addFlashAttribute(AcaoDaTela.AVISO_DE_ERRO, compraRecusada.getMessage());
            return "redirect:/carrinho";
        }
    }
}
