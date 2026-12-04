package br.edu.umc.g10.loja.apresentacao.web;

import br.edu.umc.g10.loja.dominio.compartilhado.RegraDeNegocioVioladaException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Executa uma ação disparada por um formulário e redireciona (padrão Post/Redirect/Get). Se a ação violar uma
 * regra de negócio, a mensagem vai para a próxima tela como aviso de erro.
 */
final class AcaoDaTela {

    static final String AVISO_DE_ERRO = "erro";

    private AcaoDaTela() {
    }

    static String executarEVoltarPara(String destino, RedirectAttributes avisos, Runnable acao) {
        try {
            acao.run();
        } catch (RegraDeNegocioVioladaException regraViolada) {
            avisos.addFlashAttribute(AVISO_DE_ERRO, regraViolada.getMessage());
        }
        return "redirect:" + destino;
    }
}
