package compra;

import Model.ItemCarrinho;
import compra.frete.Frete;
import java.util.List;

public abstract class ModalidadeCheckout {
    protected abstract Embalagem criarEmbalagem();

    public final Comprovante preparar(List<ItemCarrinho> itens, Frete frete) {
        return new Comprovante.Builder(itens).comEmbalagem(criarEmbalagem()).comFrete(frete).construir();
    }

    public static final class Padrao extends ModalidadeCheckout {
        protected Embalagem criarEmbalagem() {
            return new Embalagem("Padrão", Tarifas.PADRAO);
        }
    }

    public static final class Presente extends ModalidadeCheckout {
        protected Embalagem criarEmbalagem() {
            return new Embalagem("Presente", Tarifas.PRESENTE);
        }
    }
}
