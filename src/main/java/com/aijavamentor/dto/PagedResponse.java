package com.aijavamentor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "Постраничный ответ с метаданными пагинации")
public record PagedResponse<T>(
        @Schema(description = "Элементы текущей страницы")
        List<T> content,

        @Schema(description = "Номер текущей страницы с нуля")
        int page,

        @Schema(description = "Размер страницы")
        int size,

        @Schema(description = "Всего элементов по всем страницам")
        long totalElements,

        @Schema(description = "Всего страниц")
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