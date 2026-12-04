package com.example.messaging.exception;

import org.junit.jupiter.api.Test;
import org.springframework.context.support.StaticApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.messaging.Message;
import org.springframework.messaging.SubscribableChannel;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.messaging.support.ExecutorSubscribableChannel;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.messaging.converter.JacksonJsonMessageConverter;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.socket.messaging.WebSocketAnnotationMethodMessageHandler;
import org.springframework.stereotype.Controller;
import org.springframework.messaging.handler.annotation.MessageMapping;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StompExceptionHandlerTest {

    @Test
    void globalMessageAdviceRoutesProblemToAuthenticatedUsersErrorQueue() {
        StaticApplicationContext context = new StaticApplicationContext();
        context.getBeanFactory().registerSingleton("testController", new FailingMessageController());
        context.getBeanFactory().registerSingleton("stompExceptionHandler", new StompExceptionHandler());
        context.refresh();

        ExecutorSubscribableChannel inbound = new ExecutorSubscribableChannel();
        ExecutorSubscribableChannel outbound = new ExecutorSubscribableChannel();
        ExecutorSubscribableChannel brokerChannel = new ExecutorSubscribableChannel();
        List<Message<?>> brokerMessages = new ArrayList<>();
        brokerChannel.subscribe(brokerMessages::add);

        SimpMessagingTemplate brokerTemplate = new SimpMessagingTemplate(brokerChannel);
        brokerTemplate.setMessageConverter(new JacksonJsonMessageConverter());

        WebSocketAnnotationMethodMessageHandler handler =
                new WebSocketAnnotationMethodMessageHandler(inbound, outbound, brokerTemplate);
        handler.setApplicationContext(context);
        handler.setDestinationPrefixes(List.of("/app"));
        handler.setMessageConverter(new JacksonJsonMessageConverter());
        handler.afterPropertiesSet();

        SimpMessageHeaderAccessor accessor = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
        accessor.setDestination("/app/test/fail");
        accessor.setSessionId("test-session");
        accessor.setSessionAttributes(new HashMap<>());
        accessor.setUser((Principal) () -> "test-user");
        Message<?> request = MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());

        handler.handleMessage(request);

        assertThat(brokerMessages).hasSize(1);
        Message<?> errorMessage = brokerMessages.get(0);
        assertThat(errorMessage.getHeaders().get(SimpMessageHeaderAccessor.DESTINATION_HEADER))
                .isEqualTo("/user/test-user/queue/errors");
        assertThat(new String((byte[]) errorMessage.getPayload(), StandardCharsets.UTF_8))
                .contains("\"status\":401")
                .contains("Invalid authenticated user");

        handler.stop();
        context.close();
    }

    @Controller
    private static class FailingMessageController {

        @MessageMapping("/test/fail")
        public void fail() {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid authenticated user");
        }
    }
}
