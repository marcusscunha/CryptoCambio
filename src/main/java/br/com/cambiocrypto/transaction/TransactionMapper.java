package br.com.cambiocrypto.transaction;

import br.com.cambiocrypto.transaction.dto.TransactionPatchRequest;
import br.com.cambiocrypto.transaction.dto.TransactionRequest;
import br.com.cambiocrypto.transaction.dto.TransactionResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * Conversor entre os DTOs da API e a entidade {@link ExchangeTransaction}.
 *
 * <p>A implementação é gerada em tempo de compilação pelo MapStruct
 * ({@code componentModel = "spring"} registra o mapper como bean Spring).
 */
@Mapper(componentModel = "spring")
public interface TransactionMapper {

    /**
     * Converte um DTO de criação em uma nova entidade. Campos gerenciados
     * (id e datas de auditoria) são ignorados e preenchidos depois.
     */
    @org.mapstruct.Mapping(target = "id", ignore = true)
    @org.mapstruct.Mapping(target = "createdAt", ignore = true)
    @org.mapstruct.Mapping(target = "updatedAt", ignore = true)
    ExchangeTransaction toEntity(TransactionRequest request);

    /**
     * Sobrescreve todos os campos de uma entidade existente com os valores do
     * DTO (usado no PUT, que é uma substituição total).
     */
    @org.mapstruct.Mapping(target = "id", ignore = true)
    @org.mapstruct.Mapping(target = "createdAt", ignore = true)
    @org.mapstruct.Mapping(target = "updatedAt", ignore = true)
    void overwrite(TransactionRequest request, @MappingTarget ExchangeTransaction entity);

    /**
     * Atualiza apenas os campos não nulos do DTO na entidade (usado no PATCH,
     * que é uma atualização parcial).
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @org.mapstruct.Mapping(target = "id", ignore = true)
    @org.mapstruct.Mapping(target = "createdAt", ignore = true)
    @org.mapstruct.Mapping(target = "updatedAt", ignore = true)
    void patch(TransactionPatchRequest request, @MappingTarget ExchangeTransaction entity);

    /** Converte a entidade no DTO de resposta enviado ao cliente. */
    TransactionResponse toResponse(ExchangeTransaction entity);
}
