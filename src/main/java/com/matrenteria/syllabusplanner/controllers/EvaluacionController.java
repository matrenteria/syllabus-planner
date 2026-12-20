package com.matrenteria.syllabusplanner.controllers;

import com.matrenteria.syllabusplanner.dto.EvaluacionRequest;
import com.matrenteria.syllabusplanner.dto.EvaluacionResponse;
import com.matrenteria.syllabusplanner.dto.NotaEvaluacionRequest;
import com.matrenteria.syllabusplanner.services.EvaluacionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class EvaluacionController {

    private final EvaluacionService evaluacionService;

    public EvaluacionController(EvaluacionService evaluacionService) {
        this.evaluacionService = evaluacionService;
    }

    @GetMapping("/syllabi/{silaboId}/evaluaciones")
    public ResponseEntity<List<EvaluacionResponse>> listarPorSilabo(@PathVariable Long silaboId) {
        return ResponseEntity.ok(evaluacionService.listarPorSilabo(silaboId));
    }

    @PostMapping("/syllabi/{silaboId}/evaluaciones")
    public ResponseEntity<EvaluacionResponse> crear(
            @PathVariable Long silaboId,
            @Valid @RequestBody EvaluacionRequest solicitud) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(evaluacionService.crear(silaboId, solicitud));
    }

    @GetMapping("/evaluaciones/proximas")
    public ResponseEntity<List<EvaluacionResponse>> listarProximas() {
        return ResponseEntity.ok(evaluacionService.listarProximas());
    }

    @GetMapping("/evaluaciones/vencidas")
    public ResponseEntity<List<EvaluacionResponse>> listarVencidasSinNota() {
        return ResponseEntity.ok(evaluacionService.listarVencidasSinNota());
    }

    @PutMapping("/evaluaciones/{id}")
    public ResponseEntity<EvaluacionResponse> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody EvaluacionRequest solicitud) {
        return ResponseEntity.ok(evaluacionService.actualizar(id, solicitud));
    }

    @PatchMapping("/evaluaciones/{id}/nota")
    public ResponseEntity<EvaluacionResponse> registrarNota(
            @PathVariable Long id,
            @Valid @RequestBody NotaEvaluacionRequest solicitud) {
        return ResponseEntity.ok(evaluacionService.registrarNota(id, solicitud));
    }

    @DeleteMapping("/evaluaciones/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        evaluacionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}