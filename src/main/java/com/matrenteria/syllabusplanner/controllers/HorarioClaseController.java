package com.matrenteria.syllabusplanner.controllers;

import com.matrenteria.syllabusplanner.dto.HorarioClaseRequest;
import com.matrenteria.syllabusplanner.dto.HorarioClaseResponse;
import com.matrenteria.syllabusplanner.services.HorarioClaseService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HorarioClaseController {

    private final HorarioClaseService horarioClaseService;

    public HorarioClaseController(HorarioClaseService horarioClaseService) {
        this.horarioClaseService = horarioClaseService;
    }

    @GetMapping("/syllabi/{silaboId}/horarios")
    public ResponseEntity<List<HorarioClaseResponse>> listarPorSilabo(@PathVariable Long silaboId) {
        return ResponseEntity.ok(horarioClaseService.listarPorSilabo(silaboId));
    }

    @PostMapping("/syllabi/{silaboId}/horarios")
    public ResponseEntity<HorarioClaseResponse> crear(
            @PathVariable Long silaboId,
            @Valid @RequestBody HorarioClaseRequest solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(horarioClaseService.crear(silaboId, solicitud));
    }

    @GetMapping("/horarios/semanal")
    public ResponseEntity<List<HorarioClaseResponse>> listarHorarioSemanal(
            @RequestParam(required = false) String periodoAcademico) {
        return ResponseEntity.ok(horarioClaseService.listarHorarioSemanal(periodoAcademico));
    }

    @PutMapping("/horarios/{id}")
    public ResponseEntity<HorarioClaseResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody HorarioClaseRequest solicitud) {
        return ResponseEntity.ok(horarioClaseService.actualizar(id, solicitud));
    }

    @DeleteMapping("/horarios/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        horarioClaseService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}