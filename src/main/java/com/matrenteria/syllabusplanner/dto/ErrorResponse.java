package com.matrenteria.syllabusplanner.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(
        LocalDateTime fechaHora,
        int codigo,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> errores
) {
}