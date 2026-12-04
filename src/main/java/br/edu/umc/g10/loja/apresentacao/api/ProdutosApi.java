package br.edu.umc.g10.loja.apresentacao.api;

import br.edu.umc.g10.loja.aplicacao.ServicoDeCatalogo;
import br.edu.umc.g10.loja.apresentacao.api.dto.PaginaResposta;
import br.edu.umc.g10.loja.apresentacao.api.dto.ProdutoRequisicao;
import br.edu.umc.g10.loja.apresentacao.api.dto.ProdutoResposta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Recurso {@code /api/v1/produtos}: consulta pública e manutenção do catálogo pelo administrador. */
@RestController
@RequestMapping("/api/v1/produtos")
@Tag(name = "Produtos", description = "Catálogo da loja")
public class ProdutosApi {

    private final ServicoDeCatalogo catalogo;

    public ProdutosApi(ServicoDeCatalogo catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping
    @Operation(summary = "Busca produtos por nome, marca ou modelo, com paginação")
    public PaginaResposta<ProdutoResposta> buscar(@RequestParam(defaultValue = "") String busca,
                                                  @RequestParam(defaultValue = "0") @PositiveOrZero int pagina,
                                                  @RequestParam(defaultValue = "12") @Min(1) @Max(100) int tamanho) {
        return PaginaResposta.de(catalogo.buscar(busca, pagina, tamanho).converter(ProdutoResposta::de));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalha um produto")
    public ProdutoResposta detalhar(@PathVariable String id) {
        return ProdutoResposta.de(catalogo.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Cadastra um produto (somente administrador)")
    public ResponseEntity<ProdutoResposta> cadastrar(@Valid @RequestBody ProdutoRequisicao requisicao) {
        ProdutoResposta criado = ProdutoResposta.de(catalogo.cadastrar(requisicao.paraDados()));
        return ResponseEntity.created(Localizacao.doNovoRecurso(criado.id())).body(criado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza um produto (somente administrador)")
    public ProdutoResposta atualizar(@PathVariable String id, @Valid @RequestBody ProdutoRequisicao requisicao) {
        return ProdutoResposta.de(catalogo.atualizar(id, requisicao.paraDados()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Exclui um produto (somente administrador)")
    public ResponseEntity<Void> excluir(@PathVariable String id) {
        catalogo.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
