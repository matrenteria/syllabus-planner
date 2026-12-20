package com.matrenteria.syllabusplanner.dto;

import com.matrenteria.syllabusplanner.entities.EstadoEvaluacion;
import com.matrenteria.syllabusplanner.entities.Evaluacion;
import com.matrenteria.syllabusplanner.entities.TipoEvaluacion;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EvaluacionResponse(
        Long id,
        Long silaboId,
        String tituloSilabo,
        String titulo,
        TipoEvaluacion tipo,
        EstadoEvaluacion estado,
        BigDecimal pesoPorcentual,
        BigDecimal nota,
        LocalDateTime fechaEntrega,
        String observaciones,
        LocalDateTime fechaCreacion
) {
    public static EvaluacionResponse desde(Evaluacion evaluacion) {
        return new EvaluacionResponse(
                evaluacion.getId(),
                evaluacion.getSilabo().getId(),
                evaluacion.getSilabo().getTitle(),
                evaluacion.getTitulo(),
                evaluacion.getTipo(),
                evaluacion.obtenerEstadoActual(),
                evaluacion.getPesoPorcentual(),
                evaluacion.getNota(),
                evaluacion.getFechaEntrega(),
                evaluacion.getObservaciones(),
                evaluacion.getFechaCreacion()
        );
    }
}