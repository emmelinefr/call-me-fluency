package dev.alexandraemmeline.call_me_fluency.Infrastructure.WebSocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class WebSocketSessionRegistry {

    private final ConcurrentHashMap<String, Set<WebSocketSession>> sessions = new ConcurrentHashMap<>();

    public void addSession(String email, WebSocketSession session) {
        sessions.compute(email, (key, userSessions) -> {

            if (userSessions == null) {
                userSessions = ConcurrentHashMap.newKeySet();
            }

            WebSocketSession decorateSession = new ConcurrentWebSocketSessionDecorator(session, 10_000, 512_000);

            userSessions.add(decorateSession);

            return userSessions;

        });
    }

    public void removeSession(String email, WebSocketSession session) {
        sessions.computeIfPresent(email, (key, userSessions) -> {

            userSessions.removeIf(userSession -> userSession.getId().equals(session.getId()));

            if (userSessions.isEmpty()) {
                return null;
            }

            return userSessions;

        });

    }


    public void sendMessageToUser(String email, String message) {
        Set<WebSocketSession> userSessions = sessions.get(email);

        if (userSessions == null || userSessions.isEmpty()) {
            return;
        }

        for (WebSocketSession session : userSessions) {

            try {
                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(message));
                }
            } catch (IOException e) {
                log.error("Error sending WebSocket message to user {}", email, e);
                removeSession(email, session);
            }

        }
    }

}
