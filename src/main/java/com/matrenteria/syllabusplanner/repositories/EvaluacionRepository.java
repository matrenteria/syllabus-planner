package com.matrenteria.syllabusplanner.repositories;

import com.matrenteria.syllabusplanner.entities.Evaluacion;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EvaluacionRepository extends JpaRepository<Evaluacion, Long> {

    List<Evaluacion> findBySilaboIdOrderByFechaEntregaAsc(Long silaboId);

    List<Evaluacion> findByNotaIsNullAndFechaEntregaGreaterThanOrderByFechaEntregaAsc(LocalDateTime ahora);

    List<Evaluacion> findByNotaIsNullAndFechaEntregaLessThanEqualOrderByFechaEntregaAsc(LocalDateTime ahora);

    @Query("SELECT COALESCE(SUM(e.pesoPorcentual), 0) FROM Evaluacion e WHERE e.silabo.id = :silaboId")
    BigDecimal sumarPesoPorSilaboId(@Param("silaboId") Long silaboId);

    @Query("SELECT COALESCE(SUM(e.pesoPorcentual), 0) FROM Evaluacion e WHERE e.silabo.id = :silaboId AND e.id <> :idExcluido")
    BigDecimal sumarPesoPorSilaboIdExcluyendo(@Param("silaboId") Long silaboId, @Param("idExcluido") Long idExcluido);
}