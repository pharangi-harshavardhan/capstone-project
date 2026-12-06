package com.epam.ecommerce.dto;

import java.util.List;
import java.util.function.Function;

public record PageResponse<T>(List<T> content, int page, int size,
                              long totalElements, int totalPages) {
    public PageResponse {
        content = List.copyOf(content);
    }

    public <R> PageResponse<R> map(Function<? super T, ? extends R> mapper) {
        List<R> mappedContent = content.stream()
                .<R>map(item -> mapper.apply(item))
                .toList();
        return new PageResponse<R>(mappedContent, page, size, totalElements, totalPages);
    }
}
