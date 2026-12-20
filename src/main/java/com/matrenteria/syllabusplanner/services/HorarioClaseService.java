package com.matrenteria.syllabusplanner.services;

import com.matrenteria.syllabusplanner.dto.HorarioClaseRequest;
import com.matrenteria.syllabusplanner.dto.HorarioClaseResponse;
import com.matrenteria.syllabusplanner.entities.HorarioClase;
import com.matrenteria.syllabusplanner.entities.Syllabus;
import com.matrenteria.syllabusplanner.repositories.HorarioClaseRepository;
import com.matrenteria.syllabusplanner.repositories.SyllabusRepository;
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

    public HorarioClaseService(
            HorarioClaseRepository horarioClaseRepository,
            SyllabusRepository syllabusRepository) {
        this.horarioClaseRepository = horarioClaseRepository;
        this.syllabusRepository = syllabusRepository;
    }

    @Transactional(readOnly = true)
    public List<HorarioClaseResponse> listarPorSilabo(Long silaboId) {
        if (!syllabusRepository.existsById(silaboId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Sílabo no encontrado con id: " + silaboId
            );
        }

        return horarioClaseRepository.findBySilaboId(silaboId).stream()
                .sorted(ORDEN_SEMANAL)
                .map(HorarioClaseResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<HorarioClaseResponse> listarHorarioSemanal(String periodoAcademico) {
        List<HorarioClase> horarios = (periodoAcademico != null && !periodoAcademico.isBlank())
                ? horarioClaseRepository.findBySilaboAcademicTerm(periodoAcademico)
                : horarioClaseRepository.findAll();

        return horarios.stream()
                .sorted(ORDEN_SEMANAL)
                .map(HorarioClaseResponse::desde)
                .toList();
    }

    @Transactional
    public HorarioClaseResponse crear(Long silaboId, HorarioClaseRequest solicitud) {
        Syllabus silabo = syllabusRepository.findById(silaboId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sílabo no encontrado con id: " + silaboId
                ));

        validarRangoHoras(solicitud);

        boolean hayCruce = horarioClaseRepository.existeCruceHorario(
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
        HorarioClase horario = obtenerOError(id);
        validarRangoHoras(solicitud);

        boolean hayCruce = horarioClaseRepository.existeCruceHorarioExcluyendo(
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
        HorarioClase horario = obtenerOError(id);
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

    private HorarioClase obtenerOError(Long id) {
        return horarioClaseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Horario no encontrado con id: " + id
                ));
    }
}