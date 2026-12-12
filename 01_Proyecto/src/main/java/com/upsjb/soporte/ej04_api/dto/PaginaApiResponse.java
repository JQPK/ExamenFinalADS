package com.upsjb.soporte.ej04_api.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaApiResponse<T>(
        List<T> contenido,
        int pagina,
        int tamano,
        long totalElementos,
        int totalPaginas,
        boolean primera,
        boolean ultima
) {
    public static <T> PaginaApiResponse<T> desdePage(Page<T> page) {
        return new PaginaApiResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
