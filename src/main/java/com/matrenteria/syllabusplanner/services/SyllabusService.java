package com.matrenteria.syllabusplanner.services;

import com.matrenteria.syllabusplanner.dto.SyllabusRequest;
import com.matrenteria.syllabusplanner.dto.SyllabusResponse;
import com.matrenteria.syllabusplanner.entities.Syllabus;
import com.matrenteria.syllabusplanner.entities.Usuario;
import com.matrenteria.syllabusplanner.repositories.SyllabusRepository;
import com.matrenteria.syllabusplanner.security.UsuarioAutenticadoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SyllabusService {

    private final SyllabusRepository syllabusRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public SyllabusService(
            SyllabusRepository syllabusRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {
        this.syllabusRepository = syllabusRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional(readOnly = true)
    public List<SyllabusResponse> findAll(String academicTerm) {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();

        List<Syllabus> silabos = (academicTerm != null && !academicTerm.isBlank())
                ? syllabusRepository.findByUsuarioIdAndAcademicTerm(usuarioId, academicTerm)
                : syllabusRepository.findByUsuarioId(usuarioId);

        return silabos.stream()
                .map(SyllabusResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SyllabusResponse findById(Long id) {
        Syllabus silabo = obtenerDelUsuarioOError(id);
        return SyllabusResponse.from(silabo);
    }

    @Transactional
    public SyllabusResponse create(SyllabusRequest request) {
        Usuario usuarioActual = usuarioAutenticadoService.obtenerUsuarioActual();

        Syllabus silabo = new Syllabus(
                request.title(),
                request.courseCode(),
                request.academicTerm(),
                request.description()
        );
        silabo.setUsuario(usuarioActual);
        return SyllabusResponse.from(syllabusRepository.save(silabo));
    }

    @Transactional
    public SyllabusResponse update(Long id, SyllabusRequest request) {
        Syllabus silabo = obtenerDelUsuarioOError(id);
        silabo.setTitle(request.title());
        silabo.setCourseCode(request.courseCode());
        silabo.setAcademicTerm(request.academicTerm());
        silabo.setDescription(request.description());
        return SyllabusResponse.from(syllabusRepository.save(silabo));
    }

    @Transactional
    public void delete(Long id) {
        Syllabus silabo = obtenerDelUsuarioOError(id);
        syllabusRepository.delete(silabo);
    }

    private Syllabus obtenerDelUsuarioOError(Long id) {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        return syllabusRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sílabo no encontrado con id: " + id
                ));
    }
}