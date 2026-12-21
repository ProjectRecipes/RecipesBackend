package rs.recipes.projectrecipesbackend.websocket;

import lombok.RequiredArgsConstructor;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;
import rs.recipes.projectrecipesbackend.dto.NotificationDto;
import rs.recipes.projectrecipesbackend.service.impl.CustomUserDetailsService;
import rs.recipes.projectrecipesbackend.util.TokenUtils;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket endpoint for real-time notifications (US-14.B).
 * The client connects to /ws/notifications?token=JWT; every open tab of a user gets their new notifications.
 */
@Component
@RequiredArgsConstructor
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private static final String USERNAME = "username";
    private static final int SEND_TIME_LIMIT_MS = 5_000;
    private static final int BUFFER_SIZE_LIMIT = 64 * 1024;

    private final Log logger = LogFactory.getLog(getClass());

    private final TokenUtils tokenUtils;
    private final CustomUserDetailsService userDetailsService;
    private final JsonMapper jsonMapper;

    /** Open sessions of each user (one per browser tab). */
    private final Map<String, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws IOException {
        String username = authenticate(session);
        if (username == null) {
            session.close(CloseStatus.POLICY_VIOLATION.withReason("Invalid or expired token"));
            return;
        }
        session.getAttributes().put(USERNAME, username);
        WebSocketSession safeSession =
                new ConcurrentWebSocketSessionDecorator(session, SEND_TIME_LIMIT_MS, BUFFER_SIZE_LIMIT);
        sessions.computeIfAbsent(username, key -> ConcurrentHashMap.newKeySet()).add(safeSession);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Object username = session.getAttributes().get(USERNAME);
        if (username == null) {
            return;
        }
        Set<WebSocketSession> userSessions = sessions.get(username.toString());
        if (userSessions != null) {
            userSessions.removeIf(s -> s.getId().equals(session.getId()));
            if (userSessions.isEmpty()) {
                sessions.remove(username.toString());
            }
        }
    }

    /** Sends the notification to every open session of the user. */
    public void sendToUser(String username, NotificationDto notification) {
        Set<WebSocketSession> userSessions = sessions.get(username);
        if (userSessions == null || userSessions.isEmpty()) {
            return;
        }
        TextMessage message = new TextMessage(jsonMapper.writeValueAsString(notification));
        for (WebSocketSession session : userSessions) {
            try {
                if (session.isOpen()) {
                    session.sendMessage(message);
                }
            } catch (IOException | IllegalStateException e) {
                logger.debug("Could not send a notification to " + username, e);
            }
        }
    }

    /** Returns the username from a valid token in the ?token= query parameter, or null. */
    private String authenticate(WebSocketSession session) {
        if (session.getUri() == null) {
            return null;
        }
        String token = UriComponentsBuilder.fromUri(session.getUri()).build().getQueryParams().getFirst("token");
        if (token == null || token.isBlank()) {
            return null;
        }
        try {
            String username = tokenUtils.getUsernameFromToken(token);
            if (username == null) {
                return null;
            }
            return tokenUtils.validateToken(token, userDetailsService.loadUserByUsername(username)) ? username : null;
        } catch (RuntimeException e) {
            return null;
        }
    }
}
