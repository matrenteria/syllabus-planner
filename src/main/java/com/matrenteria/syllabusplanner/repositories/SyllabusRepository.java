package com.matrenteria.syllabusplanner.repositories;

import com.matrenteria.syllabusplanner.entities.Syllabus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SyllabusRepository extends JpaRepository<Syllabus, Long> {
    List<Syllabus> findByAcademicTerm(String academicTerm);
}