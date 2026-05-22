package br.com.cambiocrypto.common.web;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Envelope padrão de paginação devolvido pela API. Expõe um formato de página
 * estável e enxuto, independente da classe {@link Page} do Spring Data.
 *
 * @param <T> tipo dos itens da página
 */
@Schema(description = "Envelope padrão de paginação")
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last) {

    /**
     * Cria um {@code PageResponse} a partir de uma {@link Page} do Spring Data,
     * aplicando uma função de conversão a cada elemento.
     *
     * @param page   página de origem
     * @param mapper função que converte cada elemento ao tipo de saída
     * @return o envelope de paginação correspondente
     */
    public static <E, T> PageResponse<T> of(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(
                page.map(mapper).getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast());
    }

    /**
     * Cria um {@code PageResponse} a partir de uma {@link Page} cujos elementos
     * já são do tipo final (sem conversão).
     *
     * @param page página de origem
     * @return o envelope de paginação correspondente
     */
    public static <T> PageResponse<T> of(Page<T> page) {
        return of(page, e -> e);
    }
}
