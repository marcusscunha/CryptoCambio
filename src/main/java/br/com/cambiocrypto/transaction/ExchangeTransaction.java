package br.com.cambiocrypto.transaction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Entidade JPA que representa uma transação de câmbio cripto, persistida na
 * tabela {@code exchange_transactions}. Cada registro é uma compra ou venda
 * de uma criptomoeda contra uma moeda fiduciária.
 *
 * <p>As anotações do Lombok ({@code @Getter}, {@code @Setter}, construtores e
 * {@code @Builder}) geram o código repetitivo. Os campos {@code createdAt} e
 * {@code updatedAt} são preenchidos automaticamente pela auditoria do Spring
 * Data, ativada por {@link AuditingEntityListener}.
 */
@Entity
@Table(name = "exchange_transactions")
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExchangeTransaction {

    /** Identificador único da transação (chave primária). */
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    /** Tipo da operação: compra (BUY) ou venda (SELL). */
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 10)
    private TransactionType type;

    /** Identificador da criptomoeda no CoinGecko (ex.: "bitcoin"). */
    @Column(name = "crypto_id", nullable = false, length = 60)
    private String cryptoId;

    /** Símbolo da criptomoeda (ex.: "BTC"). */
    @Column(name = "crypto_symbol", nullable = false, length = 20)
    private String cryptoSymbol;

    /** Quantidade de criptomoeda negociada. */
    @Column(name = "crypto_amount", nullable = false, precision = 38, scale = 18)
    private BigDecimal cryptoAmount;

    /** Código ISO 4217 da moeda fiduciária (ex.: "BRL"). */
    @Column(name = "fiat_currency", nullable = false, length = 3)
    private String fiatCurrency;

    /** Valor total em moeda fiduciária. */
    @Column(name = "fiat_amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal fiatAmount;

    /** Preço unitário da criptomoeda no momento da transação. */
    @Column(name = "unit_price", nullable = false, precision = 19, scale = 8)
    private BigDecimal unitPrice;

    /** Data/hora em que a transação ocorreu. */
    @Column(name = "transaction_date", nullable = false)
    private Instant transactionDate;

    /** Anotações livres sobre a transação (opcional). */
    @Column(name = "notes", length = 500)
    private String notes;

    /** Data/hora de criação do registro (preenchida automaticamente). */
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    /** Data/hora da última atualização do registro (preenchida automaticamente). */
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
