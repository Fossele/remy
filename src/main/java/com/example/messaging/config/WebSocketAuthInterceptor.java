package com.example.messaging.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final JwtDecoder jwtDecoder;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) {
            log.warn("Rejecting inbound message without STOMP headers");
            throw new IllegalStateException("STOMP message headers are required");
        }

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authorization = accessor.getFirstNativeHeader("Authorization");
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                log.warn("STOMP CONNECT rejected sessionId={} reason=missing_bearer",
                        accessor.getSessionId());
                throw new IllegalArgumentException("Bearer token is required");
            }

            Jwt jwt;
            try {
                jwt = jwtDecoder.decode(authorization.substring(7));
            } catch (RuntimeException exception) {
                log.warn("STOMP CONNECT rejected sessionId={} reason=invalid_token exceptionType={}",
                        accessor.getSessionId(), exception.getClass().getSimpleName());
                throw exception;
            }
            UUID userId;
            try {
                userId = UUID.fromString(jwt.getSubject());
            } catch (IllegalArgumentException | NullPointerException exception) {
                log.warn("STOMP CONNECT rejected sessionId={} reason=invalid_subject",
                        accessor.getSessionId());
                throw new BadCredentialsException("JWT subject must be a user UUID");
            }

            List<String> roles = jwt.getClaimAsStringList("roles");
            if (roles == null) {
                roles = List.of();
            }
            List<SimpleGrantedAuthority> authorities = roles.stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                    .toList();
            accessor.setUser(new JwtAuthenticationToken(jwt, authorities, userId.toString()));
            log.info("STOMP CONNECT authenticated sessionId={} userId={} roleCount={}",
                    accessor.getSessionId(), userId, authorities.size());
        } else if (StompCommand.SEND.equals(accessor.getCommand())) {
            if (accessor.getUser() == null) {
                log.warn("STOMP SEND missing Principal sessionId={} destination={}",
                        accessor.getSessionId(), accessor.getDestination());
            } else {
                log.debug("STOMP SEND Principal present sessionId={} destination={}",
                        accessor.getSessionId(), accessor.getDestination());
            }
        }

        return message;
    }
}
