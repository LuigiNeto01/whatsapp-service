package br.com.whatservice.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

@Component
public class ApiErrorFactory {
    public ApiErrorResponse build(
            HttpStatus status,
            ErrorCode code,
            String message,
            HttpServletRequest request,
            List<FieldErrorResponse> details
    ) {
        return new ApiErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                code.value(),
                message,
                request == null ? "N/A" : request.getRequestURI(),
                details == null ? List.of() : details
        );
    }
}
