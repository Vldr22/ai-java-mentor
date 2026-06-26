package com.aijavamentor.utils;

import lombok.experimental.UtilityClass;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/**
 * Сборка {@link Pageable} из параметров запроса: подстановка дефолтов и проверка допустимого размера страницы.
 */
@UtilityClass
public class PaginationUtils {

    public Pageable toPageable(Integer page, Integer size, int defaultSize, int maxSize) {
        return PageRequest.of(resolvePage(page), resolveSize(size, defaultSize, maxSize));
    }

    private int resolvePage(Integer page) {
        if (page == null || page < 0) {
            return 0;
        }

        return page;
    }

    private int resolveSize(Integer size, int defaultSize, int maxSize) {
        if (size == null) {
            return defaultSize;
        }

        if (size < 1) {
            return 1;
        }

        if (size > maxSize) {
            return maxSize;
        }

        return size;
    }
}