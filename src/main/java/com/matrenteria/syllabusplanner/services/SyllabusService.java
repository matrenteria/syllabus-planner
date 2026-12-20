package com.matrenteria.syllabusplanner.services;

import com.matrenteria.syllabusplanner.dto.SyllabusRequest;
import com.matrenteria.syllabusplanner.dto.SyllabusResponse;
import com.matrenteria.syllabusplanner.entities.Syllabus;
import com.matrenteria.syllabusplanner.repositories.SyllabusRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SyllabusService {

    private final SyllabusRepository syllabusRepository;

    public SyllabusService(SyllabusRepository syllabusRepository) {
        this.syllabusRepository = syllabusRepository;
    }

    @Transactional(readOnly = true)
    public List<SyllabusResponse> findAll(String academicTerm) {
        List<Syllabus> syllabi = (academicTerm != null && !academicTerm.isBlank())
                ? syllabusRepository.findByAcademicTerm(academicTerm)
                : syllabusRepository.findAll();

        return syllabi.stream()
                .map(SyllabusResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SyllabusResponse findById(Long id) {
        Syllabus syllabus = getOrThrow(id);
        return SyllabusResponse.from(syllabus);
    }

    @Transactional
    public SyllabusResponse create(SyllabusRequest request) {
        Syllabus syllabus = new Syllabus(
                request.title(),
                request.courseCode(),
                request.academicTerm(),
                request.description()
        );
        return SyllabusResponse.from(syllabusRepository.save(syllabus));
    }

    @Transactional
    public SyllabusResponse update(Long id, SyllabusRequest request) {
        Syllabus syllabus = getOrThrow(id);
        syllabus.setTitle(request.title());
        syllabus.setCourseCode(request.courseCode());
        syllabus.setAcademicTerm(request.academicTerm());
        syllabus.setDescription(request.description());
        return SyllabusResponse.from(syllabusRepository.save(syllabus));
    }

    @Transactional
    public void delete(Long id) {
        Syllabus syllabus = getOrThrow(id);
        syllabusRepository.delete(syllabus);
    }

    private Syllabus getOrThrow(Long id) {
        return syllabusRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Syllabus no encontrado con id: " + id
                ));
    }
}