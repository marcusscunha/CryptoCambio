package br.com.cambiocrypto.common.exception;

/**
 * Lançada quando uma chamada a um serviço externo (o CoinGecko) falha. É
 * tratada pelo {@code GlobalExceptionHandler}, que a converte em uma
 * resposta HTTP 502 (Bad Gateway).
 */
public class ExternalApiException extends RuntimeException {

    /**
     * @param message descrição da falha
     * @param cause   exceção original que causou a falha
     */
    public ExternalApiException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * @param message descrição da falha
     */
    public ExternalApiException(String message) {
        super(message);
    }
}
