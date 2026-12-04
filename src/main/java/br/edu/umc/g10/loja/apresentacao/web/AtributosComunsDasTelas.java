package br.edu.umc.g10.loja.apresentacao.web;

import br.edu.umc.g10.loja.dominio.compartilhado.RecursoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.ModelAndView;

/** Dados que todas as telas usam (contador do carrinho no topo) e a página de "não encontrado". */
@ControllerAdvice(basePackageClasses = AtributosComunsDasTelas.class)
public class AtributosComunsDasTelas {

    static final String PAGINA_DE_ERRO = "error";

    private final SessaoDeCompra sessao;

    public AtributosComunsDasTelas(SessaoDeCompra sessao) {
        this.sessao = sessao;
    }

    @ModelAttribute("quantidadeNoCarrinho")
    int quantidadeNoCarrinho() {
        return sessao.carrinho().quantidadeDeUnidades();
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ModelAndView naoEncontrado(RecursoNaoEncontradoException erro) {
        ModelAndView pagina = new ModelAndView(PAGINA_DE_ERRO, HttpStatus.NOT_FOUND);
        pagina.addObject("status", HttpStatus.NOT_FOUND.value());
        pagina.addObject("mensagem", erro.getMessage());
        return pagina;
    }
}
