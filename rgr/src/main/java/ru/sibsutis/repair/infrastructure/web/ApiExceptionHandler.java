package ru.sibsutis.repair.infrastructure.web;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import ru.sibsutis.repair.application.InvalidRequestException;
import ru.sibsutis.repair.application.TechnicianNotFoundException;
import ru.sibsutis.repair.application.TicketNotFoundException;
import ru.sibsutis.repair.domain.InvalidTransitionException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentNotValidException.class,
            MethodArgumentTypeMismatchException.class})
    ProblemDetail invalidHttpRequest() {
        return problem(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", "Check the request fields and JSON format");
    }

    @ExceptionHandler(InvalidRequestException.class)
    ProblemDetail invalidRequest(InvalidRequestException exception) {
        return problem(HttpStatus.BAD_REQUEST, "INVALID_REQUEST", exception.getMessage());
    }

    @ExceptionHandler(TicketNotFoundException.class)
    ProblemDetail ticketNotFound(TicketNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "TICKET_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(TechnicianNotFoundException.class)
    ProblemDetail technicianNotFound(TechnicianNotFoundException exception) {
        return problem(HttpStatus.NOT_FOUND, "TECHNICIAN_NOT_FOUND", exception.getMessage());
    }

    @ExceptionHandler(InvalidTransitionException.class)
    ProblemDetail invalidTransition(InvalidTransitionException exception) {
        return problem(HttpStatus.CONFLICT, "INVALID_TRANSITION", exception.getMessage());
    }

    @ExceptionHandler(IOException.class)
    ProblemDetail reportExportFailed(IOException exception) {
        String detail = exception instanceof AtomicMoveNotSupportedException
                ? "The report directory does not support atomic file moves"
                : "Could not save the workload report";
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "REPORT_EXPORT_FAILED", detail);
    }

    private ProblemDetail problem(HttpStatus status, String code, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setProperty("code", code);
        return problem;
    }
}
