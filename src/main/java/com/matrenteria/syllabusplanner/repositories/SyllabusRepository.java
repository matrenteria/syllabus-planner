package com.matrenteria.syllabusplanner.repositories;

import com.matrenteria.syllabusplanner.entities.Syllabus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SyllabusRepository extends JpaRepository<Syllabus, Long> {

    List<Syllabus> findByUsuarioId(Long usuarioId);

    List<Syllabus> findByUsuarioIdAndAcademicTerm(Long usuarioId, String academicTerm);

    Optional<Syllabus> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByIdAndUsuarioId(Long id, Long usuarioId);
}