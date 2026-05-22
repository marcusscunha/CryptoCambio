package br.com.cambiocrypto.common.exception;

/**
 * Lançada quando uma regra de negócio é violada. É tratada pelo
 * {@code GlobalExceptionHandler}, que a converte em uma resposta HTTP 422.
 */
public class BusinessException extends RuntimeException {

    /**
     * @param message mensagem descrevendo a regra de negócio violada
     */
    public BusinessException(String message) {
        super(message);
    }
}
