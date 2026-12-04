package br.edu.umc.g10.loja.apresentacao.api;

import br.edu.umc.g10.loja.aplicacao.ServicoDeClientes;
import br.edu.umc.g10.loja.apresentacao.api.dto.ClienteRequisicao;
import br.edu.umc.g10.loja.apresentacao.api.dto.ClienteResposta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/** Recurso {@code /api/v1/clientes}: criação de conta (pública) e perfil do cliente autenticado. */
@RestController
@RequestMapping("/api/v1/clientes")
@Tag(name = "Clientes", description = "Cadastro e perfil")
public class ClientesApi {

    private final ServicoDeClientes servicoDeClientes;

    public ClientesApi(ServicoDeClientes servicoDeClientes) {
        this.servicoDeClientes = servicoDeClientes;
    }

    @PostMapping
    @Operation(summary = "Cria a conta de um cliente")
    public ResponseEntity<ClienteResposta> cadastrar(@Valid @RequestBody ClienteRequisicao requisicao) {
        ClienteResposta criado = ClienteResposta.de(servicoDeClientes.cadastrar(requisicao.paraNovoCliente()));
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest().path("/eu").build().toUri())
                .body(criado);
    }

    @GetMapping("/eu")
    @Operation(summary = "Mostra o perfil do cliente autenticado")
    public ClienteResposta perfil(Principal usuario) {
        return ClienteResposta.de(servicoDeClientes.buscarPorEmail(usuario.getName()));
    }
}
