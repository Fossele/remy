package com.example.messaging.config;


import com.example.messaging.dto.TypingEventPayload;
import com.example.messaging.entity.ChatMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Component
public class WebSocketEventListener {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketEventListener.class);
    private final SimpMessagingTemplate messaging;

    public WebSocketEventListener(SimpMessagingTemplate messaging) {
        this.messaging = messaging;
    }

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        java.security.Principal principal = accessor.getUser();
        logger.info("WebSocket connection established sessionId={} principalPresent={} principalNameIsUuid={}",
                accessor.getSessionId(), principal != null, hasUuidPrincipal(principal));
    }


    @EventListener
    public void onDisconnect(SessionDisconnectEvent event) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
        java.security.Principal principal = accessor.getUser();
        if (principal == null) {
            logger.warn("WebSocket disconnected without Principal sessionId={}", accessor.getSessionId());
            return;
        }
        String username = principal.getName();
        Authentication authentication = principal instanceof Authentication candidate ? candidate : null;
        if (authentication instanceof JwtAuthenticationToken jwtAuthentication) {
            String tokenUsername = jwtAuthentication.getToken().getClaimAsString("username");
            if (tokenUsername != null) {
                username = tokenUsername;
            }
        }
        logger.info("WebSocket disconnected sessionId={} username={}", accessor.getSessionId(), username);
        messaging.convertAndSend("/topic/public",
                new ChatMessage( null, username, Instant.now()));

        Map<String, Object> sessionAttributes = accessor.getSessionAttributes();
        String activeChannelId = sessionAttributes == null
                ? null
                : (String) sessionAttributes.get("activeChannelId");

        if (username != null && activeChannelId != null) {
            logger.info("User {} disconnected abruptly from channel {}", username, activeChannelId);

            // Create a stop-typing payload
            TypingEventPayload typingEvent = new TypingEventPayload(username, false);

            // Broadcast stop-typing to the channel so active receivers clear immediately
            messaging.convertAndSend(
                    "/topic/channel." + activeChannelId + ".typing",
                    typingEvent
            );
        }
    }

    private boolean hasUuidPrincipal(java.security.Principal principal) {
        if (principal == null || principal.getName() == null) {
            return false;
        }
        try {
            UUID.fromString(principal.getName());
            return true;
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}