package com.matrenteria.syllabusplanner.dto;

import com.matrenteria.syllabusplanner.entities.TipoEvaluacion;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EvaluacionRequest(
        @NotBlank(message = "El título de la evaluación es obligatorio")
        @Size(max = 150, message = "El título no puede superar los 150 caracteres")
        String titulo,

        @NotNull(message = "El tipo de evaluación es obligatorio")
        TipoEvaluacion tipo,

        @NotNull(message = "El peso porcentual es obligatorio")
        @DecimalMin(value = "0.01", message = "El peso debe ser mayor a 0")
        @DecimalMax(value = "100.00", message = "El peso no puede superar el 100%")
        BigDecimal pesoPorcentual,

        @NotNull(message = "La fecha de entrega es obligatoria")
        LocalDateTime fechaEntrega,

        String observaciones
) {
}