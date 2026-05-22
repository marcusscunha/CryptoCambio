package br.com.cambiocrypto.common.exception;

/**
 * Lançada quando um recurso solicitado não existe. É tratada pelo
 * {@code GlobalExceptionHandler}, que a converte em uma resposta HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    /**
     * @param message mensagem descrevendo o recurso não encontrado
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
