package compra;

import Model.ItemCarrinho;
import compra.frete.SelecaoFrete;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

public final class CompraService {
    private final RegistroPedidos pedidos;

    public CompraService(RegistroPedidos pedidos) { this.pedidos = pedidos; }

    public Comprovante confirmar(String email, UUID checkoutId, List<ItemCarrinho> itens,
                                 ModalidadeCheckout modalidade, SelecaoFrete entrega) throws SQLException {
        Comprovante recibo = modalidade.preparar(itens, entrega.montar());
        pedidos.registrar(email, checkoutId, recibo);
        return recibo;
    }
}
