package com.matrenteria.syllabusplanner.repositories;

import com.matrenteria.syllabusplanner.entities.Evaluacion;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {

    List<Evaluacion> findBySilaboIdAndSilaboUsuarioIdOrderByFechaEntregaAsc(Long silaboId, Long usuarioId);

    List<Evaluacion> findBySilaboUsuarioIdAndNotaIsNullAndFechaEntregaGreaterThanOrderByFechaEntregaAsc(
            Long usuarioId,
            LocalDateTime ahora
    );

    List<Evaluacion> findBySilaboUsuarioIdAndNotaIsNullAndFechaEntregaLessThanEqualOrderByFechaEntregaAsc(
            Long usuarioId,
            LocalDateTime ahora
    );

    Optional<Evaluacion> findByIdAndSilaboUsuarioId(Long id, Long usuarioId);

    @Query("SELECT COALESCE(SUM(e.pesoPorcentual), 0) FROM Evaluacion e WHERE e.silabo.id = :silaboId")
    BigDecimal sumarPesoPorSilaboId(@Param("silaboId") Long silaboId);

    @Query("SELECT COALESCE(SUM(e.pesoPorcentual), 0) FROM Evaluacion e WHERE e.silabo.id = :silaboId AND e.id <> :idExcluido")
    BigDecimal sumarPesoPorSilaboIdExcluyendo(@Param("silaboId") Long silaboId, @Param("idExcluido") Long idExcluido);
}