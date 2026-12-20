package com.matrenteria.syllabusplanner.services;

import com.matrenteria.syllabusplanner.dto.HorarioClaseRequest;
import com.matrenteria.syllabusplanner.dto.HorarioClaseResponse;
import com.matrenteria.syllabusplanner.entities.HorarioClase;
import com.matrenteria.syllabusplanner.entities.Syllabus;
import com.matrenteria.syllabusplanner.repositories.HorarioClaseRepository;
import com.matrenteria.syllabusplanner.repositories.SyllabusRepository;
import com.matrenteria.syllabusplanner.security.UsuarioAutenticadoService;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class HorarioClaseService {

    private static final Comparator<HorarioClase> ORDEN_SEMANAL =
            Comparator.comparing(HorarioClase::getDiaSemana)
                    .thenComparing(HorarioClase::getHoraInicio);

    private final HorarioClaseRepository horarioClaseRepository;
    private final SyllabusRepository syllabusRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public HorarioClaseService(
            HorarioClaseRepository horarioClaseRepository,
            SyllabusRepository syllabusRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {
        this.horarioClaseRepository = horarioClaseRepository;
        this.syllabusRepository = syllabusRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional(readOnly = true)
    public List<HorarioClaseResponse> listarPorSilabo(Long silaboId) {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        if (!syllabusRepository.existsByIdAndUsuarioId(silaboId, usuarioId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Sílabo no encontrado con id: " + silaboId
            );
        }

        return horarioClaseRepository.findBySilaboIdAndSilaboUsuarioId(silaboId, usuarioId).stream()
                .sorted(ORDEN_SEMANAL)
                .map(HorarioClaseResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HorarioClaseResponse> listarHorarioSemanal(String periodoAcademico) {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        List<HorarioClase> horarios = (periodoAcademico != null && !periodoAcademico.isBlank())
                ? horarioClaseRepository.findBySilaboUsuarioIdAndSilaboAcademicTerm(usuarioId, periodoAcademico)
                : horarioClaseRepository.findBySilaboUsuarioId(usuarioId);

        return horarios.stream()
                .sorted(ORDEN_SEMANAL)
                .map(HorarioClaseResponse::desde)
                .toList();
    }

    @Transactional
    public HorarioClaseResponse crear(Long silaboId, HorarioClaseRequest solicitud) {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        Syllabus silabo = syllabusRepository.findByIdAndUsuarioId(silaboId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sílabo no encontrado con id: " + silaboId
                ));

        validarRangoHoras(solicitud);

        boolean hayCruce = horarioClaseRepository.existeCruceHorario(
                usuarioId,
                solicitud.diaSemana(),
                silabo.getAcademicTerm(),
                solicitud.horaInicio(),
                solicitud.horaFin()
        );
        if (hayCruce) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una clase registrada que se cruza el "
                            + solicitud.diaSemana() + " entre "
                            + solicitud.horaInicio() + " y " + solicitud.horaFin()
            );
        }

        HorarioClase horario = new HorarioClase();
        horario.setSilabo(silabo);
        aplicarCampos(horario, solicitud);

        return HorarioClaseResponse.desde(horarioClaseRepository.save(horario));
    }

    @Transactional
    public HorarioClaseResponse actualizar(Long id, HorarioClaseRequest solicitud) {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        HorarioClase horario = obtenerDelUsuarioOError(id, usuarioId);
        validarRangoHoras(solicitud);

        boolean hayCruce = horarioClaseRepository.existeCruceHorarioExcluyendo(
                usuarioId,
                solicitud.diaSemana(),
                horario.getSilabo().getAcademicTerm(),
                id,
                solicitud.horaInicio(),
                solicitud.horaFin()
        );
        if (hayCruce) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El cambio genera un cruce de horario el "
                            + solicitud.diaSemana() + " entre "
                            + solicitud.horaInicio() + " y " + solicitud.horaFin()
            );
        }

        aplicarCampos(horario, solicitud);
        return HorarioClaseResponse.desde(horarioClaseRepository.save(horario));
    }

    @Transactional
    public void eliminar(Long id) {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        HorarioClase horario = obtenerDelUsuarioOError(id, usuarioId);
        horarioClaseRepository.delete(horario);
    }

    private void validarRangoHoras(HorarioClaseRequest solicitud) {
        if (!solicitud.horaFin().isAfter(solicitud.horaInicio())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La hora de fin debe ser posterior a la hora de inicio"
            );
        }
    }

    private void aplicarCampos(HorarioClase horario, HorarioClaseRequest solicitud) {
        horario.setDiaSemana(solicitud.diaSemana());
        horario.setHoraInicio(solicitud.horaInicio());
        horario.setHoraFin(solicitud.horaFin());
        horario.setModalidad(solicitud.modalidad());
        horario.setAula(solicitud.aula());
        horario.setProfesor(solicitud.profesor());
    }

    private HorarioClase obtenerDelUsuarioOError(Long id, Long usuarioId) {
        return horarioClaseRepository.findByIdAndSilaboUsuarioId(id, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Horario no encontrado con id: " + id
                ));
    }
}