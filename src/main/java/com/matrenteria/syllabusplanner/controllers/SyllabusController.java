package com.matrenteria.syllabusplanner.controllers;

import com.matrenteria.syllabusplanner.dto.SyllabusRequest;
import com.matrenteria.syllabusplanner.dto.SyllabusResponse;
import com.matrenteria.syllabusplanner.services.SyllabusService;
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
@RequestMapping("/api/syllabi")
public class SyllabusController {

    private final SyllabusService syllabusService;

    public SyllabusController(SyllabusService syllabusService) {
        this.syllabusService = syllabusService;
    }

    @GetMapping
    public ResponseEntity<List<SyllabusResponse>> findAll(
            @RequestParam(required = false) String academicTerm) {
        return ResponseEntity.ok(syllabusService.findAll(academicTerm));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SyllabusResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(syllabusService.findById(id));
    }

    @PostMapping
    public ResponseEntity<SyllabusResponse> create(@Valid @RequestBody SyllabusRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(syllabusService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SyllabusResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SyllabusRequest request) {
        return ResponseEntity.ok(syllabusService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        syllabusService.delete(id);
        return ResponseEntity.noContent().build();
    }
}