package br.com.ctn.exception;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.persistence.OptimisticLockException;

@RestControllerAdvice
public class ApiExceptionHandler {
    public record ErrorResponse(
            Instant timestamp,
            int status,
            String error,
            String message,
            String path,
            List<Map<String, String>> fieldErrors) {
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> validation(
            MethodArgumentNotValidException exception,
            jakarta.servlet.http.HttpServletRequest request) {
        var fieldErrors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of("field", error.getField(), "message", error.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest().body(new ErrorResponse(Instant.now(), 400, "VALIDATION_ERROR",
                "Existem campos inválidos.", request.getRequestURI(), fieldErrors));
    }

    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class, NoSuchElementException.class})
    public ResponseEntity<ErrorResponse> business(
            RuntimeException exception,
            jakarta.servlet.http.HttpServletRequest request) {
        int status = exception instanceof NoSuchElementException ? 404 : 400;
        var fieldErrors = exception.getMessage() != null
                && exception.getMessage().toLowerCase().contains("data final")
                ? List.of(Map.of("field", "dataFimVigencia", "message", exception.getMessage()))
                : List.<Map<String, String>>of();
        return ResponseEntity.status(status).body(new ErrorResponse(Instant.now(), status, "BUSINESS_ERROR",
                exception.getMessage(), request.getRequestURI(), fieldErrors));
    }

    @ExceptionHandler(OptimisticLockException.class)
    public ResponseEntity<ErrorResponse> conflict(
            OptimisticLockException exception,
            jakarta.servlet.http.HttpServletRequest request) {
        return ResponseEntity.status(409).body(new ErrorResponse(
                Instant.now(), 409, "CONCURRENT_UPDATE", exception.getMessage(),
                request.getRequestURI(), List.of()));
    }
}
