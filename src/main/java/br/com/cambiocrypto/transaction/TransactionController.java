package br.com.cambiocrypto.transaction;

import br.com.cambiocrypto.common.web.PageResponse;
import br.com.cambiocrypto.transaction.dto.TransactionPatchRequest;
import br.com.cambiocrypto.transaction.dto.TransactionRequest;
import br.com.cambiocrypto.transaction.dto.TransactionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * Controlador REST das transações de câmbio cripto.
 *
 * <p>Expõe o CRUD completo sob {@code /transactions}. Recebe as requisições
 * HTTP, delega as regras ao {@link TransactionService} e devolve as respostas.
 */
@RestController
@RequestMapping(value = "/transactions", produces = "application/json")
@Tag(name = "Transactions", description = "CRUD de transações de câmbio cripto")
public class TransactionController {

    private final TransactionService service;

    public TransactionController(TransactionService service) {
        this.service = service;
    }

    /**
     * GET /transactions — lista as transações de forma paginada.
     *
     * @param pageable paginação recebida via {@code ?page=&size=}
     * @return uma página de transações no envelope padrão
     */
    @GetMapping
    @Operation(summary = "Lista paginada de transações")
    public PageResponse<TransactionResponse> list(
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        Page<TransactionResponse> page = service.list(pageable);
        return PageResponse.of(page);
    }

    /**
     * GET /transactions/{id} — busca uma transação específica.
     *
     * @param id identificador da transação
     * @return a transação encontrada
     */
    @GetMapping("/{id}")
    @Operation(summary = "Busca uma transação por ID")
    public TransactionResponse get(@PathVariable UUID id) {
        return service.findById(id);
    }

    /**
     * POST /transactions — cria uma nova transação.
     *
     * @param request dados da transação (validados por Bean Validation)
     * @return 201 Created com a transação criada e o header {@code Location}
     */
    @PostMapping(consumes = "application/json")
    @Operation(summary = "Cria uma nova transação")
    public ResponseEntity<TransactionResponse> create(@Valid @RequestBody TransactionRequest request) {
        TransactionResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    /**
     * PUT /transactions/{id} — substitui completamente uma transação.
     *
     * @param id      identificador da transação
     * @param request novos dados (todos os campos)
     * @return a transação atualizada
     */
    @PutMapping(value = "/{id}", consumes = "application/json")
    @Operation(summary = "Substitui completamente uma transação (idempotente)")
    public TransactionResponse replace(@PathVariable UUID id, @Valid @RequestBody TransactionRequest request) {
        return service.replace(id, request);
    }

    /**
     * PATCH /transactions/{id} — atualiza parcialmente uma transação.
     *
     * @param id      identificador da transação
     * @param request campos a alterar (apenas os informados)
     * @return a transação atualizada
     */
    @PatchMapping(value = "/{id}", consumes = "application/json")
    @Operation(summary = "Atualiza parcialmente uma transação")
    public TransactionResponse patch(@PathVariable UUID id, @Valid @RequestBody TransactionPatchRequest request) {
        return service.patch(id, request);
    }

    /**
     * DELETE /transactions/{id} — remove uma transação.
     *
     * @param id identificador da transação
     * @return 204 No Content
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Remove uma transação")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
