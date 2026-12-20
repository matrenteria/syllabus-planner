package com.matrenteria.syllabusplanner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SyllabusRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no puede superar los 150 caracteres")
        String title,

        @Size(max = 40, message = "El código de curso no puede superar los 40 caracteres")
        String courseCode,

        @Size(max = 20, message = "El periodo académico no puede superar los 20 caracteres")
        String academicTerm,

        String description
) {
}