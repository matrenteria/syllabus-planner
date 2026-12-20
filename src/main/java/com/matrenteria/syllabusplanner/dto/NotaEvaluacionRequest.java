package com.matrenteria.syllabusplanner.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record NotaEvaluacionRequest(
        @NotNull(message = "La nota es obligatoria")
        @DecimalMin(value = "0.00", message = "La nota no puede ser negativa")
        @DecimalMax(value = "20.00", message = "La nota no puede superar 20")
        BigDecimal nota
) {
}