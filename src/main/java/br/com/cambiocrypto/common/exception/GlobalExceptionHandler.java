package br.com.cambiocrypto.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Tratamento de erros centralizado e padronizado da API.
 *
 * <p>Captura as exceções lançadas pelos controladores e as converte em
 * respostas {@link ProblemDetail} (formato RFC 7807, {@code application/problem+json}),
 * com título, detalhe e status HTTP consistentes — sem vazar stack traces.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private static final URI ABOUT_BLANK = URI.create("about:blank");

    /** Recurso inexistente -> 404 Not Found. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(ResourceNotFoundException ex, HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Recurso não encontrado", ex.getMessage(), request);
    }

    /** Regra de negócio violada -> 422 Unprocessable Entity. */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handleBusiness(BusinessException ex, HttpServletRequest request) {
        return build(HttpStatus.UNPROCESSABLE_ENTITY, "Regra de negócio violada", ex.getMessage(), request);
    }

    /** Falha ao chamar um serviço externo (CoinGecko) -> 502 Bad Gateway. */
    @ExceptionHandler(ExternalApiException.class)
    public ResponseEntity<ProblemDetail> handleExternal(ExternalApiException ex, HttpServletRequest request) {
        log.warn("Falha em API externa: {}", ex.getMessage());
        return build(HttpStatus.BAD_GATEWAY, "Falha ao integrar com serviço externo", ex.getMessage(), request);
    }

    /** Violação de restrições de validação em parâmetros -> 422, com a lista de violações. */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ProblemDetail> handleConstraint(ConstraintViolationException ex, HttpServletRequest request) {
        List<Map<String, String>> violations = ex.getConstraintViolations().stream()
                .map(v -> Map.of(
                        "field", v.getPropertyPath().toString(),
                        "message", v.getMessage()))
                .toList();
        ProblemDetail problem = problem(HttpStatus.UNPROCESSABLE_ENTITY,
                "Parâmetros inválidos", "Há valores que violam as restrições.", request);
        problem.setProperty("violations", violations);
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(problem);
    }

    /** Violação de integridade no banco (ex.: chave duplicada) -> 409 Conflict. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        String detail = ex.getMostSpecificCause() != null
                ? ex.getMostSpecificCause().getMessage()
                : ex.getMessage();
        return build(HttpStatus.CONFLICT, "Conflito de integridade", detail, request);
    }

    /** Argumento inválido -> 400 Bad Request. */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ProblemDetail> handleIllegalArgument(IllegalArgumentException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Requisição inválida", ex.getMessage(), request);
    }

    /** Qualquer exceção não prevista -> 500 Internal Server Error (genérico, sem vazar detalhes). */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Erro inesperado", ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR,
                "Erro interno", "Ocorreu um erro inesperado. Tente novamente mais tarde.", request);
    }

    /** Falha de validação do corpo da requisição ({@code @Valid}) -> 422, com a lista de campos inválidos. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> {
                    Map<String, String> m = new LinkedHashMap<>();
                    m.put("field", err.getField());
                    m.put("message", err.getDefaultMessage());
                    return m;
                })
                .toList();
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNPROCESSABLE_ENTITY);
        problem.setType(ABOUT_BLANK);
        problem.setTitle("Parâmetros inválidos");
        problem.setDetail("Há campos inválidos na requisição.");
        problem.setProperty("timestamp", Instant.now());
        problem.setProperty("errors", errors);
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(problem);
    }

    /** Corpo da requisição ilegível (JSON malformado) -> 400 Bad Request. */
    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setType(ABOUT_BLANK);
        problem.setTitle("JSON inválido");
        problem.setDetail("O corpo da requisição não pôde ser lido.");
        problem.setProperty("timestamp", Instant.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    /** Método HTTP não suportado pelo recurso -> 405, com o header {@code Allow}. */
    @Override
    protected ResponseEntity<Object> handleHttpRequestMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.METHOD_NOT_ALLOWED);
        problem.setType(ABOUT_BLANK);
        problem.setTitle("Método HTTP não permitido");
        problem.setDetail("O método %s não é suportado neste recurso.".formatted(ex.getMethod()));
        problem.setProperty("timestamp", Instant.now());
        if (ex.getSupportedMethods() != null) {
            problem.setProperty("supportedMethods", List.of(ex.getSupportedMethods()));
        }
        HttpHeaders responseHeaders = new HttpHeaders();
        if (ex.getSupportedHttpMethods() != null) {
            responseHeaders.setAllow(ex.getSupportedHttpMethods());
        }
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).headers(responseHeaders).body(problem);
    }

    /** Monta a resposta {@link ResponseEntity} a partir de um {@link ProblemDetail}. */
    private ResponseEntity<ProblemDetail> build(HttpStatus status, String title, String detail, HttpServletRequest request) {
        return ResponseEntity.status(status).body(problem(status, title, detail, request));
    }

    /** Cria um {@link ProblemDetail} preenchido com tipo, título, detalhe, instância e timestamp. */
    private ProblemDetail problem(HttpStatus status, String title, String detail, HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setType(ABOUT_BLANK);
        problem.setTitle(title);
        problem.setDetail(detail);
        problem.setInstance(URI.create(request.getRequestURI()));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}
