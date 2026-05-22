package br.com.cambiocrypto.transaction.dto;

import br.com.cambiocrypto.transaction.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * DTO de saída que representa uma transação retornada pela API. É o formato
 * devolvido ao cliente nas respostas de consulta, criação e atualização.
 */
@Schema(description = "Representação de uma transação de câmbio")
public record TransactionResponse(
        UUID id,
        TransactionType type,
        String cryptoId,
        String cryptoSymbol,
        BigDecimal cryptoAmount,
        String fiatCurrency,
        BigDecimal fiatAmount,
        BigDecimal unitPrice,
        Instant transactionDate,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {
}
