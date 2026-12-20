package com.matrenteria.syllabusplanner.exceptions;

import com.matrenteria.syllabusplanner.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(
            MethodArgumentNotValidException excepcion,
            HttpServletRequest peticion) {

        Map<String, String> erroresCampos = new LinkedHashMap<>();
        for (FieldError campoError : excepcion.getBindingResult().getFieldErrors()) {
            erroresCampos.put(campoError.getField(), campoError.getDefaultMessage());
        }

        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "Error de validación en los datos enviados",
                peticion.getRequestURI(),
                erroresCampos
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> manejarResponseStatus(
            ResponseStatusException excepcion,
            HttpServletRequest peticion) {

        HttpStatusCode codigoEstado = excepcion.getStatusCode();
        HttpStatus estadoResuelto = HttpStatus.resolve(codigoEstado.value());
        String nombreError = (estadoResuelto != null) ? estadoResuelto.getReasonPhrase() : codigoEstado.toString();
        String mensaje = (excepcion.getReason() != null) ? excepcion.getReason() : nombreError;

        ErrorResponse cuerpo = new ErrorResponse(
                LocalDateTime.now(),
                codigoEstado.value(),
                nombreError,
                mensaje,
                peticion.getRequestURI(),
                Map.of()
        );
        return ResponseEntity.status(codigoEstado).body(cuerpo);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarJsonInvalido(
            HttpMessageNotReadableException excepcion,
            HttpServletRequest peticion) {

        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                "El cuerpo JSON tiene un formato inválido o un valor de enum/fecha incorrecto",
                peticion.getRequestURI(),
                Map.of()
        );
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> manejarTipoParametroInvalido(
            MethodArgumentTypeMismatchException excepcion,
            HttpServletRequest peticion) {

        String mensaje = "El parámetro '" + excepcion.getName() + "' tiene un valor inválido: " + excepcion.getValue();
        return construirRespuesta(
                HttpStatus.BAD_REQUEST,
                mensaje,
                peticion.getRequestURI(),
                Map.of()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> manejarIntegridadDatos(
            DataIntegrityViolationException excepcion,
            HttpServletRequest peticion) {

        return construirRespuesta(
                HttpStatus.CONFLICT,
                "La operación incumple una restricción de integridad en la base de datos",
                peticion.getRequestURI(),
                Map.of()
        );
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> manejarCredencialesInvalidas(
            BadCredentialsException excepcion,
            HttpServletRequest peticion) {

        return construirRespuesta(
                HttpStatus.UNAUTHORIZED,
                "Correo o contraseña incorrectos",
                peticion.getRequestURI(),
                Map.of()
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarErrorGeneral(
            Exception excepcion,
            HttpServletRequest peticion) {

        return construirRespuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error interno inesperado",
                peticion.getRequestURI(),
                Map.of()
        );
    }

    private ResponseEntity<ErrorResponse> construirRespuesta(
            HttpStatus estado,
            String mensaje,
            String ruta,
            Map<String, String> errores) {

        ErrorResponse cuerpo = new ErrorResponse(
                LocalDateTime.now(),
                estado.value(),
                estado.getReasonPhrase(),
                mensaje,
                ruta,
                errores
        );
        return ResponseEntity.status(estado).body(cuerpo);
    }
}