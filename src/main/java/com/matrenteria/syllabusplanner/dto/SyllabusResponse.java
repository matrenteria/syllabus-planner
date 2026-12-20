package com.matrenteria.syllabusplanner.dto;

import com.matrenteria.syllabusplanner.entities.Syllabus;
import java.time.LocalDateTime;

public record SyllabusResponse(
        Long id,
        String title,
        String courseCode,
        String academicTerm,
        String description,
        LocalDateTime createdAt
) {
    public static SyllabusResponse from(Syllabus syllabus) {
        return new SyllabusResponse(
                syllabus.getId(),
                syllabus.getTitle(),
                syllabus.getCourseCode(),
                syllabus.getAcademicTerm(),
                syllabus.getDescription(),
                syllabus.getCreatedAt()
        );
    }
}