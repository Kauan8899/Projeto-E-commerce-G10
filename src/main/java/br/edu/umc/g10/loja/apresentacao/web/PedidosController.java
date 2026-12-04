package br.edu.umc.g10.loja.apresentacao.web;

import br.edu.umc.g10.loja.aplicacao.ServicoDePedidos;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/** Histórico de pedidos do cliente e comprovante de cada pedido. */
@Controller
@RequestMapping("/pedidos")
public class PedidosController {

    private final ServicoDePedidos servicoDePedidos;

    public PedidosController(ServicoDePedidos servicoDePedidos) {
        this.servicoDePedidos = servicoDePedidos;
    }

    @GetMapping
    public String listar(Principal usuario, Model modelo) {
        modelo.addAttribute("pedidos", servicoDePedidos.listarDoCliente(usuario.getName()));
        return "pedidos";
    }

    @GetMapping("/{id}")
    public String detalhar(@PathVariable String id, Principal usuario, Model modelo) {
        modelo.addAttribute("pedido", servicoDePedidos.buscarDoCliente(usuario.getName(), id));
        return "pedido";
    }
}
