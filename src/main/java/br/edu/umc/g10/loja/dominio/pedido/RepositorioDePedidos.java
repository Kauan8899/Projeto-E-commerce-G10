package br.edu.umc.g10.loja.dominio.pedido;

import java.util.List;
import java.util.Optional;

/** Porta de persistência de pedidos (Inversão de Dependência). */
public interface RepositorioDePedidos {

    Pedido salvar(Pedido pedido);

    /** Pedidos do cliente, do mais recente para o mais antigo (relacionamento 1:n cliente → pedidos). */
    List<Pedido> listarDoCliente(String clienteId);

    /** Busca o pedido só se ele pertencer ao cliente informado. */
    Optional<Pedido> buscarDoCliente(String pedidoId, String clienteId);
}
