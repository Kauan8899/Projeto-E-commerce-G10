package br.edu.umc.g10.loja.apresentacao.web;

import br.edu.umc.g10.loja.aplicacao.ServicoDeClientes;
import br.edu.umc.g10.loja.dominio.cliente.TipoDeEndereco;
import br.edu.umc.g10.loja.dominio.compartilhado.RegraDeNegocioVioladaException;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Telas da conta: entrar, criar conta e alterar senha. O processamento do login e do logout é feito pelo
 * Spring Security (ver {@code ConfiguracaoDeSeguranca}); aqui só são exibidas as telas.
 */
@Controller
public class ContaController {

    private static final String TELA_DE_CADASTRO = "cadastro";
    private static final String TELA_DE_SENHA = "alterar-senha";

    private final ServicoDeClientes servicoDeClientes;

    public ContaController(ServicoDeClientes servicoDeClientes) {
        this.servicoDeClientes = servicoDeClientes;
    }

    @ModelAttribute("tiposDeEndereco")
    TipoDeEndereco[] tiposDeEndereco() {
        return TipoDeEndereco.values();
    }

    @GetMapping("/entrar")
    public String entrar() {
        return "entrar";
    }

    @GetMapping("/cadastro")
    public String cadastro(Model modelo) {
        modelo.addAttribute("formulario", FormularioDeCadastro.vazio());
        return TELA_DE_CADASTRO;
    }

    @PostMapping("/cadastro")
    public String cadastrar(@ModelAttribute("formulario") FormularioDeCadastro formulario, Model modelo) {
        try {
            servicoDeClientes.cadastrar(formulario.paraNovoCliente());
            return "redirect:/entrar?cadastrado";
        } catch (RegraDeNegocioVioladaException cadastroRecusado) {
            modelo.addAttribute(AcaoDaTela.AVISO_DE_ERRO, cadastroRecusado.getMessage());
            return TELA_DE_CADASTRO;
        }
    }

    @GetMapping("/conta/senha")
    public String formularioDeSenha() {
        return TELA_DE_SENHA;
    }

    @PostMapping("/conta/senha")
    public String alterarSenha(@RequestParam String senhaAtual, @RequestParam String novaSenha,
                               @RequestParam String confirmacao, Principal usuario, Model modelo) {
        try {
            servicoDeClientes.alterarSenha(usuario.getName(), senhaAtual, novaSenha, confirmacao);
            return "redirect:/conta/senha?alterada";
        } catch (RegraDeNegocioVioladaException trocaRecusada) {
            modelo.addAttribute(AcaoDaTela.AVISO_DE_ERRO, trocaRecusada.getMessage());
            return TELA_DE_SENHA;
        }
    }
}
