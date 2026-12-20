package com.matrenteria.syllabusplanner.dto;

import com.matrenteria.syllabusplanner.entities.DiaSemana;
import com.matrenteria.syllabusplanner.entities.ModalidadClase;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;

public record HorarioClaseRequest(
        @NotNull(message = "El día de la semana es obligatorio")
        DiaSemana diaSemana,

        @NotNull(message = "La hora de inicio es obligatoria")
        @Schema(type = "string", example = "08:00")
        LocalTime horaInicio,

        @NotNull(message = "La hora de fin es obligatoria")
        @Schema(type = "string", example = "10:00")
        LocalTime horaFin,

        @NotNull(message = "La modalidad es obligatoria")
        ModalidadClase modalidad,

        @Size(max = 100, message = "El aula no puede superar los 100 caracteres")
        String aula,

        @Size(max = 120, message = "El nombre del profesor no puede superar los 120 caracteres")
        String profesor
) {
}