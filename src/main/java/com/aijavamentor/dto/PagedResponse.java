package com.aijavamentor.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Постраничный ответ: содержимое страницы и минимум метаданных пагинации.
 * Своя обёртка вместо Spring {@link Page} — стабильный контракт без лишних полей.
 */
public record PagedResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {

    public static <T> PagedResponse<T> from(Page<T> page) {
        return new PagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
}