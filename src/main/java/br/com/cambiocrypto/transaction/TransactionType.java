package br.com.cambiocrypto.transaction;

/**
 * Tipo de uma transação de câmbio cripto.
 */
public enum TransactionType {

    /** Compra de criptomoeda (entra cripto, sai moeda fiduciária). */
    BUY,

    /** Venda de criptomoeda (sai cripto, entra moeda fiduciária). */
    SELL
}
