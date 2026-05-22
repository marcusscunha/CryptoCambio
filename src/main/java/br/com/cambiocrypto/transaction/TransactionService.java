package br.com.cambiocrypto.transaction;

import br.com.cambiocrypto.common.exception.ResourceNotFoundException;
import br.com.cambiocrypto.transaction.dto.TransactionPatchRequest;
import br.com.cambiocrypto.transaction.dto.TransactionRequest;
import br.com.cambiocrypto.transaction.dto.TransactionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Regras de negócio das transações de câmbio cripto.
 *
 * <p>Concentra as operações de CRUD, delegando a persistência ao
 * {@link TransactionRepository} e a conversão de/para DTOs ao
 * {@link TransactionMapper}.
 */
@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final TransactionRepository repository;
    private final TransactionMapper mapper;

    public TransactionService(TransactionRepository repository, TransactionMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * Retorna uma página de transações.
     *
     * @param pageable parâmetros de paginação (página e tamanho)
     * @return página de transações já convertidas em DTO de resposta
     */
    @Transactional(readOnly = true)
    public Page<TransactionResponse> list(Pageable pageable) {
        log.debug("Listando transações - página {}, tamanho {}",
                pageable.getPageNumber(), pageable.getPageSize());
        return repository.findAll(pageable).map(mapper::toResponse);
    }

    /**
     * Busca uma transação pelo seu identificador.
     *
     * @param id identificador da transação
     * @return a transação encontrada, em formato de DTO
     * @throws ResourceNotFoundException se não existir transação com esse id
     */
    @Transactional(readOnly = true)
    public TransactionResponse findById(UUID id) {
        return mapper.toResponse(load(id));
    }

    /**
     * Cria uma nova transação, gerando seu identificador.
     *
     * @param request dados da transação a criar
     * @return a transação criada, em formato de DTO
     */
    @Transactional
    public TransactionResponse create(TransactionRequest request) {
        ExchangeTransaction entity = mapper.toEntity(request);
        entity.setId(UUID.randomUUID());
        ExchangeTransaction saved = repository.save(entity);
        log.info("Transação criada: id={}, tipo={}, cripto={}",
                saved.getId(), saved.getType(), saved.getCryptoId());
        return mapper.toResponse(saved);
    }

    /**
     * Substitui completamente uma transação existente (operação do PUT).
     *
     * @param id      identificador da transação a substituir
     * @param request novos dados (todos os campos)
     * @return a transação atualizada, em formato de DTO
     * @throws ResourceNotFoundException se não existir transação com esse id
     */
    @Transactional
    public TransactionResponse replace(UUID id, TransactionRequest request) {
        ExchangeTransaction entity = load(id);
        mapper.overwrite(request, entity);
        log.info("Transação substituída (PUT): id={}", id);
        return mapper.toResponse(repository.save(entity));
    }

    /**
     * Atualiza parcialmente uma transação (operação do PATCH): apenas os
     * campos informados (não nulos) são alterados.
     *
     * @param id      identificador da transação a atualizar
     * @param request campos a alterar
     * @return a transação atualizada, em formato de DTO
     * @throws ResourceNotFoundException se não existir transação com esse id
     */
    @Transactional
    public TransactionResponse patch(UUID id, TransactionPatchRequest request) {
        ExchangeTransaction entity = load(id);
        mapper.patch(request, entity);
        log.info("Transação atualizada (PATCH): id={}", id);
        return mapper.toResponse(repository.save(entity));
    }

    /**
     * Remove uma transação.
     *
     * @param id identificador da transação a remover
     * @throws ResourceNotFoundException se não existir transação com esse id
     */
    @Transactional
    public void delete(UUID id) {
        ExchangeTransaction entity = load(id);
        repository.delete(entity);
        log.info("Transação removida: id={}", id);
    }

    /**
     * Carrega uma transação pelo id ou lança exceção se não existir.
     * Método auxiliar reaproveitado pelas operações que precisam de uma
     * transação já existente.
     */
    private ExchangeTransaction load(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada: " + id));
    }
}
