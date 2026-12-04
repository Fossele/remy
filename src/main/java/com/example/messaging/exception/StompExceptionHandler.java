package com.example.messaging.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.messaging.Message;
import org.springframework.messaging.converter.MessageConversionException;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;

@ControllerAdvice
@Slf4j
public class StompExceptionHandler {

    @MessageExceptionHandler
    @SendToUser(value = "/queue/errors", broadcast = false)
    public ProblemDetail handleMessageException(Exception exception, Message<?> message, Principal principal) {
        String destination = (String) message.getHeaders().get(SimpMessageHeaderAccessor.DESTINATION_HEADER);
        String sessionId = (String) message.getHeaders().get(SimpMessageHeaderAccessor.SESSION_ID_HEADER);
        boolean principalPresent = principal != null;

        if (exception instanceof ResponseStatusException statusException) {
            String detail = statusException.getReason() == null
                    ? "The message could not be processed."
                    : statusException.getReason();
            log.warn("STOMP message rejected status={} destination={} sessionId={} principalPresent={} exceptionType={}",
                    statusException.getStatusCode().value(), destination, sessionId, principalPresent,
                    exception.getClass().getSimpleName());
            return problem(statusException.getStatusCode(), detail);
        }
        if (exception instanceof AccessDeniedException) {
            log.warn("STOMP message rejected status=403 destination={} sessionId={} principalPresent={} exceptionType={}",
                    destination, sessionId, principalPresent, exception.getClass().getSimpleName());
            return problem(HttpStatus.FORBIDDEN, "You are not allowed to perform this action.");
        }
        if (exception instanceof AuthenticationException) {
            log.warn("STOMP message rejected status=401 destination={} sessionId={} principalPresent={} exceptionType={}",
                    destination, sessionId, principalPresent, exception.getClass().getSimpleName());
            return problem(HttpStatus.UNAUTHORIZED, "Authentication failed.");
        }
        if (exception instanceof MessageConversionException || exception instanceof IllegalArgumentException) {
            log.warn("STOMP message rejected status=400 destination={} sessionId={} principalPresent={} exceptionType={}",
                    destination, sessionId, principalPresent, exception.getClass().getSimpleName());
            return problem(HttpStatus.BAD_REQUEST, "The message payload is invalid.");
        }
        Throwable cause = exception.getCause();
        log.error("Unhandled STOMP message exception destination={} sessionId={} principalPresent={} exceptionType={} causeType={}",
                destination, sessionId, principalPresent, exception.getClass().getName(),
                cause == null ? null : cause.getClass().getName());
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "The message could not be processed.");
    }

    private ProblemDetail problem(HttpStatusCode status, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        HttpStatus resolvedStatus = HttpStatus.resolve(status.value());
        problem.setTitle(resolvedStatus == null ? "Request failed" : resolvedStatus.getReasonPhrase());
        return problem;
    }
}
