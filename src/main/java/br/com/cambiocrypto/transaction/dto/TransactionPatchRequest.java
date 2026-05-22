package br.com.cambiocrypto.transaction.dto;

import br.com.cambiocrypto.transaction.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * DTO de entrada usado na atualização parcial (PATCH) de uma transação.
 * Todos os campos são opcionais: apenas os informados (não nulos) são
 * alterados. Quando preenchidos, são validados pelas mesmas regras do
 * {@link TransactionRequest}.
 */
@Schema(description = "Atualização parcial de transação - todos os campos são opcionais")
public record TransactionPatchRequest(

        TransactionType type,

        @Size(max = 60)
        String cryptoId,

        @Size(max = 20)
        String cryptoSymbol,

        @DecimalMin(value = "0.0", inclusive = false)
        @Digits(integer = 20, fraction = 18)
        BigDecimal cryptoAmount,

        @Pattern(regexp = "^[A-Z]{3}$")
        String fiatCurrency,

        @DecimalMin(value = "0.0", inclusive = false)
        @Digits(integer = 15, fraction = 4)
        BigDecimal fiatAmount,

        @DecimalMin(value = "0.0", inclusive = false)
        @Digits(integer = 11, fraction = 8)
        BigDecimal unitPrice,

        @PastOrPresent
        Instant transactionDate,

        @Size(max = 500)
        String notes
) {
}
