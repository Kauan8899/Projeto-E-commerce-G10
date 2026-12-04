package br.edu.umc.g10.loja.aplicacao;

import br.edu.umc.g10.loja.dominio.compartilhado.RecursoNaoEncontradoException;
import br.edu.umc.g10.loja.dominio.pedido.Pedido;
import br.edu.umc.g10.loja.dominio.pedido.RepositorioDePedidos;
import java.util.List;
import org.springframework.stereotype.Service;

/** Consulta do histórico de pedidos. Um cliente só enxerga os próprios pedidos. */
@Service
public class ServicoDePedidos {

    private final ServicoDeClientes servicoDeClientes;
    private final RepositorioDePedidos pedidos;

    public ServicoDePedidos(ServicoDeClientes servicoDeClientes, RepositorioDePedidos pedidos) {
        this.servicoDeClientes = servicoDeClientes;
        this.pedidos = pedidos;
    }

    public List<Pedido> listarDoCliente(String emailDoCliente) {
        return pedidos.listarDoCliente(servicoDeClientes.buscarPorEmail(emailDoCliente).id());
    }

    public Pedido buscarDoCliente(String emailDoCliente, String pedidoId) {
        String clienteId = servicoDeClientes.buscarPorEmail(emailDoCliente).id();
        return pedidos.buscarDoCliente(pedidoId, clienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado."));
    }
}
