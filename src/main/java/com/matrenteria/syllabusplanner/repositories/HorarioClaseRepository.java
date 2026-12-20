package com.matrenteria.syllabusplanner.repositories;

import com.matrenteria.syllabusplanner.entities.DiaSemana;
import com.matrenteria.syllabusplanner.entities.HorarioClase;
import java.time.LocalTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HorarioClaseRepository extends JpaRepository<HorarioClase, Long> {

    List<HorarioClase> findBySilaboId(Long silaboId);

    List<HorarioClase> findBySilaboAcademicTerm(String periodoAcademico);

    @Query("""
            SELECT COUNT(h) > 0 FROM HorarioClase h
            WHERE h.diaSemana = :diaSemana
              AND (:periodo IS NULL OR h.silabo.academicTerm = :periodo)
              AND h.horaInicio < :horaFin
              AND h.horaFin > :horaInicio
            """)
    boolean existeCruceHorario(
            @Param("diaSemana") DiaSemana diaSemana,
            @Param("periodo") String periodo,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFin") LocalTime horaFin
    );

    @Query("""
            SELECT COUNT(h) > 0 FROM HorarioClase h
            WHERE h.diaSemana = :diaSemana
              AND (:periodo IS NULL OR h.silabo.academicTerm = :periodo)
              AND h.id <> :idExcluido
              AND h.horaInicio < :horaFin
              AND h.horaFin > :horaInicio
            """)
    boolean existeCruceHorarioExcluyendo(
            @Param("diaSemana") DiaSemana diaSemana,
            @Param("periodo") String periodo,
            @Param("idExcluido") Long idExcluido,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFin") LocalTime horaFin
    );
}