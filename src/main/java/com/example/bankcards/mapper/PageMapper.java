package com.example.bankcards.mapper;

import com.example.bankcards.dto.response.PageResponse;
import java.util.function.Function;
import org.springframework.data.domain.Page;

public final class PageMapper {

    private PageMapper() {
    }

    public static <T, R> PageResponse<R> toResponse(Page<T> page, Function<T, R> mapper) {
        return new PageResponse<>(
            page.map(mapper).getContent(),
            page.getNumber(),
            page.getSize(),
            page.getTotalElements(),
            page.getTotalPages()
        );
    }
}
