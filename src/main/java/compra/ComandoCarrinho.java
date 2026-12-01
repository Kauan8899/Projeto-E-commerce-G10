package compra;

import Model.ItemCarrinho;
import Model.Produto;
import java.util.*;

public interface ComandoCarrinho {
    List<ItemCarrinho> executar(List<ItemCarrinho> itens);

    record Remover(int id) implements ComandoCarrinho {
        public List<ItemCarrinho> executar(List<ItemCarrinho> itens) {
            return itens.stream().filter(i -> i.produto().id() != id).toList();
        }
    }

    record Atualizar(Produto produto, int quantidade) implements ComandoCarrinho {
        public List<ItemCarrinho> executar(List<ItemCarrinho> itens) {
            if (quantidade <= 0) return new Remover(produto.id()).executar(itens);
            if (quantidade > produto.estoque()) throw new IllegalArgumentException("Quantidade acima do estoque.");
            List<ItemCarrinho> novos = new ArrayList<>(itens);
            for (int i = 0; i < novos.size(); i++) {
                if (novos.get(i).produto().id() == produto.id()) {
                    novos.set(i, new ItemCarrinho(produto, quantidade));
                    return List.copyOf(novos);
                }
            }
            throw new IllegalArgumentException("Item ausente do carrinho.");
        }
    }

    record Adicionar(Produto produto) implements ComandoCarrinho {
        public List<ItemCarrinho> executar(List<ItemCarrinho> itens) {
            for (ItemCarrinho item : itens) {
                if (item.produto().id() == produto.id()) {
                    if (item.quantidade() >= produto.estoque()) throw new IllegalArgumentException("Estoque insuficiente.");
                    return new Atualizar(produto, item.quantidade() + 1).executar(itens);
                }
            }
            if (produto.estoque() < 1) throw new IllegalArgumentException("Produto esgotado.");
            List<ItemCarrinho> novos = new ArrayList<>(itens);
            novos.add(new ItemCarrinho(produto, 1));
            return List.copyOf(novos);
        }
    }
}
