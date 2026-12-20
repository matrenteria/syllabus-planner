package com.matrenteria.syllabusplanner.repositories;

import com.matrenteria.syllabusplanner.entities.DiaSemana;
import com.matrenteria.syllabusplanner.entities.HorarioClase;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface HorarioClaseRepository extends JpaRepository<HorarioClase, Long> {

    List<HorarioClase> findBySilaboIdAndSilaboUsuarioId(Long silaboId, Long usuarioId);

    List<HorarioClase> findBySilaboUsuarioId(Long usuarioId);

    List<HorarioClase> findBySilaboUsuarioIdAndSilaboAcademicTerm(Long usuarioId, String periodoAcademico);

    Optional<HorarioClase> findByIdAndSilaboUsuarioId(Long id, Long usuarioId);

    @Query("""
            SELECT COUNT(h) > 0 FROM HorarioClase h
            WHERE h.silabo.usuario.id = :usuarioId
              AND h.diaSemana = :diaSemana
              AND (:periodo IS NULL OR h.silabo.academicTerm = :periodo)
              AND h.horaInicio < :horaFin
              AND h.horaFin > :horaInicio
            """)
    boolean existeCruceHorario(
            @Param("usuarioId") Long usuarioId,
            @Param("diaSemana") DiaSemana diaSemana,
            @Param("periodo") String periodo,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFin") LocalTime horaFin
    );

    @Query("""
            SELECT COUNT(h) > 0 FROM HorarioClase h
            WHERE h.silabo.usuario.id = :usuarioId
              AND h.diaSemana = :diaSemana
              AND (:periodo IS NULL OR h.silabo.academicTerm = :periodo)
              AND h.id <> :idExcluido
              AND h.horaInicio < :horaFin
              AND h.horaFin > :horaInicio
            """)
    boolean existeCruceHorarioExcluyendo(
            @Param("usuarioId") Long usuarioId,
            @Param("diaSemana") DiaSemana diaSemana,
            @Param("periodo") String periodo,
            @Param("idExcluido") Long idExcluido,
            @Param("horaInicio") LocalTime horaInicio,
            @Param("horaFin") LocalTime horaFin
    );
}