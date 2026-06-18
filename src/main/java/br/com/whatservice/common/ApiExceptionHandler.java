package br.com.whatservice.common;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {
    private final ApiErrorFactory errors;

    public ApiExceptionHandler(ApiErrorFactory errors) {
        this.errors = errors;
    }

    @ExceptionHandler(ApiException.class)
    ResponseEntity<ApiErrorResponse> api(ApiException ex, HttpServletRequest request) {
        var body = errors.build(ex.getStatus(), ex.getCode(), ex.getMessage(), request, List.of());
        return ResponseEntity.status(ex.getStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        var details = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> new FieldErrorResponse(error.getField(), error.getDefaultMessage()))
                .toList();
        var code = ErrorCode.ERROR_VALIDACAO_001;
        return ResponseEntity.unprocessableEntity().body(errors.build(HttpStatus.UNPROCESSABLE_ENTITY, code, code.template(), request, details));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ResponseEntity<ApiErrorResponse> constraint(ConstraintViolationException ex, HttpServletRequest request) {
        var details = ex.getConstraintViolations().stream()
                .map(error -> new FieldErrorResponse(String.valueOf(error.getPropertyPath()), error.getMessage()))
                .toList();
        var code = ErrorCode.ERROR_VALIDACAO_001;
        return ResponseEntity.unprocessableEntity().body(errors.build(HttpStatus.UNPROCESSABLE_ENTITY, code, code.template(), request, details));
    }

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class
    })
    ResponseEntity<ApiErrorResponse> badRequest(Exception ex, HttpServletRequest request) {
        var code = ErrorCode.ERROR_REQUISICAO_001;
        return ResponseEntity.badRequest().body(errors.build(HttpStatus.BAD_REQUEST, code, code.template(), request, List.of()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    ResponseEntity<ApiErrorResponse> notFound(NoResourceFoundException ex, HttpServletRequest request) {
        var code = ErrorCode.ERROR_RECURSO_001;
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errors.build(HttpStatus.NOT_FOUND, code, code.template(), request, List.of()));
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ApiErrorResponse> generic(Exception ex, HttpServletRequest request) {
        var code = ErrorCode.ERROR_INTERNO_001;
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errors.build(HttpStatus.INTERNAL_SERVER_ERROR, code, code.template(), request, List.of()));
    }
}
