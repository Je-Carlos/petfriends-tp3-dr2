package com.br.infnet.petfriendstp3dr2.veterinarios.interfaces.rest;

import com.br.infnet.petfriendstp3dr2.veterinarios.application.IntegracaoIndisponivelException;
import com.br.infnet.petfriendstp3dr2.veterinarios.application.RecursoNaoEncontradoException;
import com.br.infnet.petfriendstp3dr2.veterinarios.domain.RegraNegocioException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalidRequest(MethodArgumentNotValidException exception, HttpServletRequest request) {
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Requisição inválida",
                "Um ou mais campos são inválidos", request);
        List<Violation> violations = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> new Violation(error.getField(), error.getDefaultMessage()))
                .toList();
        problem.setProperty("violations", violations);
        return problem;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    ProblemDetail constraint(ConstraintViolationException exception, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "Requisição inválida",
                exception.getMessage(), request);
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail notFound(RecursoNaoEncontradoException exception, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "Recurso não encontrado", exception.getMessage(), request);
    }

    @ExceptionHandler(RegraNegocioException.class)
    ProblemDetail business(RegraNegocioException exception, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "Conflito de regra de negócio",
                exception.getMessage(), request);
    }

    @ExceptionHandler(IntegracaoIndisponivelException.class)
    ProblemDetail unavailable(IntegracaoIndisponivelException exception, HttpServletRequest request) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "Integração indisponível",
                exception.getMessage(), request);
    }

    private ProblemDetail problem(HttpStatus status, String title, String detail,
            HttpServletRequest request) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        String correlationId = request.getHeader("X-Correlation-Id");
        if (correlationId != null) {
            problem.setProperty("correlationId", correlationId);
        }
        return problem;
    }

    record Violation(String field, String message) {
    }
}
