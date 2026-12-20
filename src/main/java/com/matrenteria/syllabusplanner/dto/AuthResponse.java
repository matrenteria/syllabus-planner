package com.matrenteria.syllabusplanner.dto;

import com.matrenteria.syllabusplanner.entities.RolUsuario;

public record AuthResponse(
        String token,
        String tipo,
        String correo,
        String nombreCompleto,
        RolUsuario rol
) {
}