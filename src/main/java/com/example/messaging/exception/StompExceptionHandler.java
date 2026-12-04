package com.example.messaging.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@ControllerAdvice
@Slf4j
public class StompExceptionHandler {

    @MessageExceptionHandler
    @SendToUser(value = "/queue/errors", broadcast = false)
    public ProblemDetail handleMessageException(Exception exception) {
        if (exception instanceof ResponseStatusException statusException) {
            String detail = statusException.getReason() == null
                    ? "The message could not be processed."
                    : statusException.getReason();
            return problem(statusException.getStatusCode(), detail);
        }
        if (exception instanceof AccessDeniedException) {
            return problem(HttpStatus.FORBIDDEN, "You are not allowed to perform this action.");
        }
        if (exception instanceof MessageConversionException || exception instanceof IllegalArgumentException) {
            return problem(HttpStatus.BAD_REQUEST, "The message payload is invalid.");
        }
        log.error("Unhandled WebSocket message exception type={}", exception.getClass().getName());
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "The message could not be processed.");
    }

    private ProblemDetail problem(HttpStatusCode status, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        HttpStatus resolvedStatus = HttpStatus.resolve(status.value());
        problem.setTitle(resolvedStatus == null ? "Request failed" : resolvedStatus.getReasonPhrase());
        return problem;
    }
}
