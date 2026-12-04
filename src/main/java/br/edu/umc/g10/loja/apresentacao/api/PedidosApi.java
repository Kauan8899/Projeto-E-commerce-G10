package br.edu.umc.g10.loja.apresentacao.api;

import br.edu.umc.g10.loja.aplicacao.ServicoDeCarrinho;
import br.edu.umc.g10.loja.aplicacao.ServicoDeCompra;
import br.edu.umc.g10.loja.aplicacao.ServicoDePedidos;
import br.edu.umc.g10.loja.apresentacao.api.dto.PedidoRequisicao;
import br.edu.umc.g10.loja.apresentacao.api.dto.PedidoResposta;
import br.edu.umc.g10.loja.dominio.carrinho.Carrinho;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Recurso {@code /api/v1/pedidos}: simulação, compra e histórico do cliente autenticado. */
@RestController
@RequestMapping("/api/v1/pedidos")
@Tag(name = "Pedidos", description = "Compras do cliente autenticado")
public class PedidosApi {

    private final ServicoDeCarrinho servicoDeCarrinho;
    private final ServicoDeCompra servicoDeCompra;
    private final ServicoDePedidos servicoDePedidos;

    public PedidosApi(ServicoDeCarrinho servicoDeCarrinho, ServicoDeCompra servicoDeCompra,
                      ServicoDePedidos servicoDePedidos) {
        this.servicoDeCarrinho = servicoDeCarrinho;
        this.servicoDeCompra = servicoDeCompra;
        this.servicoDePedidos = servicoDePedidos;
    }

    @PostMapping("/simulacao")
    @Operation(summary = "Calcula subtotal, desconto, frete (Decorator) e total sem gravar o pedido")
    public PedidoResposta simular(@Valid @RequestBody PedidoRequisicao requisicao, Principal usuario) {
        Carrinho carrinho = servicoDeCarrinho.montar(requisicao.itensSolicitados());
        return PedidoResposta.de(servicoDeCompra.previsualizar(usuario.getName(), carrinho, requisicao.entrega()));
    }

    @PostMapping
    @Operation(summary = "Finaliza uma compra: dá baixa no estoque e grava o pedido pago via PIX")
    public ResponseEntity<PedidoResposta> comprar(@Valid @RequestBody PedidoRequisicao requisicao,
                                                  Principal usuario) {
        Carrinho carrinho = servicoDeCarrinho.montar(requisicao.itensSolicitados());
        PedidoResposta criado = PedidoResposta.de(servicoDeCompra.finalizar(usuario.getName(), carrinho,
                requisicao.entrega(), requisicao.observacoesInformadas()));
        return ResponseEntity.created(Localizacao.doNovoRecurso(criado.id())).body(criado);
    }

    @GetMapping
    @Operation(summary = "Lista os pedidos do cliente autenticado, do mais recente para o mais antigo")
    public List<PedidoResposta> listar(Principal usuario) {
        return servicoDePedidos.listarDoCliente(usuario.getName()).stream().map(PedidoResposta::de).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha um pedido do cliente autenticado")
    public PedidoResposta detalhar(@PathVariable String id, Principal usuario) {
        return PedidoResposta.de(servicoDePedidos.buscarDoCliente(usuario.getName(), id));
    }
}
