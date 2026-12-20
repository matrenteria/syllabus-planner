package com.matrenteria.syllabusplanner.services;

import com.matrenteria.syllabusplanner.dto.EvaluacionRequest;
import com.matrenteria.syllabusplanner.dto.EvaluacionResponse;
import com.matrenteria.syllabusplanner.dto.NotaEvaluacionRequest;
import com.matrenteria.syllabusplanner.entities.Evaluacion;
import com.matrenteria.syllabusplanner.entities.Syllabus;
import com.matrenteria.syllabusplanner.repositories.EvaluacionRepository;
import com.matrenteria.syllabusplanner.repositories.SyllabusRepository;
import com.matrenteria.syllabusplanner.security.UsuarioAutenticadoService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EvaluacionService {

    private static final BigDecimal PESO_MAXIMO = new BigDecimal("100.00");

    private final EvaluacionRepository evaluacionRepository;
    private final SyllabusRepository syllabusRepository;
    private final UsuarioAutenticadoService usuarioAutenticadoService;

    public EvaluacionService(
            EvaluacionRepository evaluacionRepository,
            SyllabusRepository syllabusRepository,
            UsuarioAutenticadoService usuarioAutenticadoService) {
        this.evaluacionRepository = evaluacionRepository;
        this.syllabusRepository = syllabusRepository;
        this.usuarioAutenticadoService = usuarioAutenticadoService;
    }

    @Transactional(readOnly = true)
    public List<EvaluacionResponse> listarPorSilabo(Long silaboId) {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        verificarPropiedadSilabo(silaboId, usuarioId);

        return evaluacionRepository
                .findBySilaboIdAndSilaboUsuarioIdOrderByFechaEntregaAsc(silaboId, usuarioId)
                .stream()
                .map(EvaluacionResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EvaluacionResponse> listarProximas() {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        return evaluacionRepository
                .findBySilaboUsuarioIdAndNotaIsNullAndFechaEntregaGreaterThanOrderByFechaEntregaAsc(
                        usuarioId,
                        LocalDateTime.now()
                )
                .stream()
                .map(EvaluacionResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EvaluacionResponse> listarVencidasSinNota() {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        return evaluacionRepository
                .findBySilaboUsuarioIdAndNotaIsNullAndFechaEntregaLessThanEqualOrderByFechaEntregaAsc(
                        usuarioId,
                        LocalDateTime.now()
                )
                .stream()
                .map(EvaluacionResponse::desde)
                .toList();
    }

    @Transactional
    public EvaluacionResponse crear(Long silaboId, EvaluacionRequest solicitud) {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        Syllabus silabo = syllabusRepository.findByIdAndUsuarioId(silaboId, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Sílabo no encontrado con id: " + silaboId
                ));

        BigDecimal pesoActual = evaluacionRepository.sumarPesoPorSilaboId(silaboId);
        validarPesoTotal(pesoActual, solicitud.pesoPorcentual());

        Evaluacion evaluacion = new Evaluacion();
        evaluacion.setSilabo(silabo);
        aplicarCamposBase(evaluacion, solicitud);
        evaluacion.setEstado(evaluacion.obtenerEstadoActual());

        return EvaluacionResponse.desde(evaluacionRepository.save(evaluacion));
    }

    @Transactional
    public EvaluacionResponse actualizar(Long id, EvaluacionRequest solicitud) {
        Evaluacion evaluacion = obtenerDelUsuarioOError(id);
        Long silaboId = evaluacion.getSilabo().getId();

        BigDecimal otrosPesos = evaluacionRepository.sumarPesoPorSilaboIdExcluyendo(silaboId, id);
        validarPesoTotal(otrosPesos, solicitud.pesoPorcentual());

        aplicarCamposBase(evaluacion, solicitud);
        evaluacion.setEstado(evaluacion.obtenerEstadoActual());
        return EvaluacionResponse.desde(evaluacionRepository.save(evaluacion));
    }

    @Transactional
    public EvaluacionResponse registrarNota(Long id, NotaEvaluacionRequest solicitud) {
        Evaluacion evaluacion = obtenerDelUsuarioOError(id);

        if (evaluacion.getFechaEntrega().isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Aún no puedes registrar la nota porque la evaluación sigue pendiente (fecha: "
                            + evaluacion.getFechaEntrega() + ")"
            );
        }

        evaluacion.setNota(solicitud.nota());
        evaluacion.setEstado(evaluacion.obtenerEstadoActual());
        return EvaluacionResponse.desde(evaluacionRepository.save(evaluacion));
    }

    @Transactional
    public void eliminar(Long id) {
        Evaluacion evaluacion = obtenerDelUsuarioOError(id);
        evaluacionRepository.delete(evaluacion);
    }

    private void aplicarCamposBase(Evaluacion evaluacion, EvaluacionRequest solicitud) {
        evaluacion.setTitulo(solicitud.titulo());
        evaluacion.setTipo(solicitud.tipo());
        evaluacion.setPesoPorcentual(solicitud.pesoPorcentual());
        evaluacion.setFechaEntrega(solicitud.fechaEntrega());
        evaluacion.setObservaciones(solicitud.observaciones());
    }

    private void validarPesoTotal(BigDecimal pesoExistente, BigDecimal pesoNuevo) {
        BigDecimal pesoTotal = pesoExistente.add(pesoNuevo);
        if (pesoTotal.compareTo(PESO_MAXIMO) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La suma de pesos del sílabo superaría el 100% (actual: " + pesoExistente + "%)"
            );
        }
    }

    private void verificarPropiedadSilabo(Long silaboId, Long usuarioId) {
        if (!syllabusRepository.existsByIdAndUsuarioId(silaboId, usuarioId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Sílabo no encontrado con id: " + silaboId
            );
        }
    }

    private Evaluacion obtenerDelUsuarioOError(Long id) {
        Long usuarioId = usuarioAutenticadoService.obtenerUsuarioActual().getId();
        return evaluacionRepository.findByIdAndSilaboUsuarioId(id, usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Evaluación no encontrada con id: " + id
                ));
    }
}