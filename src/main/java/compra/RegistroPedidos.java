package compra;

import java.sql.SQLException;
import java.util.UUID;

public interface RegistroPedidos {
    void registrar(String email, UUID checkoutId, Comprovante recibo) throws SQLException;
}
