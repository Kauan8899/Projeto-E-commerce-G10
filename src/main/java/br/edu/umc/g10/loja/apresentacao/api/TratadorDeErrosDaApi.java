package br.edu.umc.g10.loja.apresentacao.api;

import br.edu.umc.g10.loja.dominio.compartilhado.DadoDuplicadoException;
import br.edu.umc.g10.loja.dominio.compartilhado.RecursoNaoEncontradoException;
import br.edu.umc.g10.loja.dominio.compartilhado.RegraDeNegocioVioladaException;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Converte as exceções da API em respostas {@code application/problem+json} (RFC 9457), em português:
 * 400 para requisição malformada, 404 para recurso inexistente, 409 para dado duplicado e 422 para regra de
 * negócio violada. Só vale para os controllers REST deste pacote; as telas têm a sua própria página de erro.
 */
@RestControllerAdvice(basePackageClasses = TratadorDeErrosDaApi.class)
public class TratadorDeErrosDaApi extends ResponseEntityExceptionHandler {

    static final String CAMPOS_INVALIDOS = "campos";

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail recursoNaoEncontrado(RecursoNaoEncontradoException erro) {
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", erro.getMessage());
    }

    @ExceptionHandler(DadoDuplicadoException.class)
    ProblemDetail dadoDuplicado(DadoDuplicadoException erro) {
        return problema(HttpStatus.CONFLICT, "Dado duplicado", erro.getMessage());
    }

    /** Dois cadastros simultâneos com o mesmo e-mail, CPF ou SKU: o índice único do MongoDB barra o segundo. */
    @ExceptionHandler(DuplicateKeyException.class)
    ProblemDetail chaveDuplicada() {
        return problema(HttpStatus.CONFLICT, "Dado duplicado", "Já existe um registro com estes dados.");
    }

    @ExceptionHandler(RegraDeNegocioVioladaException.class)
    ProblemDetail regraDeNegocioViolada(RegraDeNegocioVioladaException erro) {
        return problema(HttpStatus.UNPROCESSABLE_CONTENT, "Regra de negócio violada", erro.getMessage());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException erro,
                                                                  HttpHeaders cabecalhos, HttpStatusCode status,
                                                                  WebRequest requisicao) {
        Map<String, String> campos = new TreeMap<>();
        for (FieldError campo : erro.getBindingResult().getFieldErrors()) {
            campos.putIfAbsent(campo.getField(), campo.getDefaultMessage());
        }
        ProblemDetail problema = problema(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "Um ou mais campos não foram preenchidos corretamente.");
        problema.setProperty(CAMPOS_INVALIDOS, campos);
        return ResponseEntity.badRequest().body(problema);
    }

    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException erro,
                                                                            HttpHeaders cabecalhos,
                                                                            HttpStatusCode status,
                                                                            WebRequest requisicao) {
        return ResponseEntity.badRequest().body(problema(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "Os parâmetros de paginação estão fora dos limites permitidos."));
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException erro,
                                                                  HttpHeaders cabecalhos, HttpStatusCode status,
                                                                  WebRequest requisicao) {
        return ResponseEntity.badRequest().body(problema(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "O corpo da requisição não é um JSON válido ou tem valores de tipo errado."));
    }

    private static ProblemDetail problema(HttpStatus status, String titulo, String detalhe) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, detalhe);
        problema.setTitle(titulo);
        return problema;
    }
}
