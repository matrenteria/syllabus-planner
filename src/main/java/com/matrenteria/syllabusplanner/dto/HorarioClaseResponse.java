package com.matrenteria.syllabusplanner.dto;

import com.matrenteria.syllabusplanner.entities.DiaSemana;
import com.matrenteria.syllabusplanner.entities.HorarioClase;
import com.matrenteria.syllabusplanner.entities.ModalidadClase;
import java.time.LocalTime;

public record HorarioClaseResponse(
        Long id,
        Long silaboId,
        String tituloSilabo,
        String codigoCurso,
        String periodoAcademico,
        DiaSemana diaSemana,
        LocalTime horaInicio,
        LocalTime horaFin,
        ModalidadClase modalidad,
        String aula,
        String profesor
) {
    public static HorarioClaseResponse desde(HorarioClase horario) {
        return new HorarioClaseResponse(
                horario.getId(),
                horario.getSilabo().getId(),
                horario.getSilabo().getTitle(),
                horario.getSilabo().getCourseCode(),
                horario.getSilabo().getAcademicTerm(),
                horario.getDiaSemana(),
                horario.getHoraInicio(),
                horario.getHoraFin(),
                horario.getModalidad(),
                horario.getAula(),
                horario.getProfesor()
        );
    }
}
