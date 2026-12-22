
package dev.alexandraemmeline.call_me_fluency.Infrastructure.WebSocket;

import dev.alexandraemmeline.call_me_fluency.Core.Domains.PracticeSessionDomain;
import dev.alexandraemmeline.call_me_fluency.Core.Exceptions.InvalidPracticeSessionStateException;
import dev.alexandraemmeline.call_me_fluency.Core.Exceptions.PracticeSessionNotFoundException;
import dev.alexandraemmeline.call_me_fluency.Core.UseCases.PracticeSession.CancelPracticeSessionUseCase;
import dev.alexandraemmeline.call_me_fluency.Core.UseCases.PracticeSession.FindPracticeSessionByIdUseCase;
import dev.alexandraemmeline.call_me_fluency.Core.UseCases.PracticeSession.FinishPracticeSessionUseCase;
import dev.alexandraemmeline.call_me_fluency.Core.UseCases.PracticeSession.StartPracticeSessionUseCase;
import dev.alexandraemmeline.call_me_fluency.Infrastructure.DTOs.PracticeSessionAction.PracticeSessionWebSocketMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.security.access.AccessDeniedException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@Component
@Slf4j
public class SessionWebSocketHandler extends TextWebSocketHandler {

    private final WebSocketSessionRegistry webSocketSessionRegistry;
    private final StartPracticeSessionUseCase startPracticeSessionUseCase;
    private final CancelPracticeSessionUseCase cancelPracticeSessionUseCase;
    private final FinishPracticeSessionUseCase finishPracticeSessionUseCase;
    private final FindPracticeSessionByIdUseCase findPracticeSessionByIdUseCase;
    private final ObjectMapper objectMapper;

    public SessionWebSocketHandler(
            WebSocketSessionRegistry webSocketSessionRegistry,
            StartPracticeSessionUseCase startPracticeSessionUseCase,
            CancelPracticeSessionUseCase cancelPracticeSessionUseCase,
            FinishPracticeSessionUseCase finishPracticeSessionUseCase,
            FindPracticeSessionByIdUseCase findPracticeSessionByIdUseCase,
            ObjectMapper objectMapper
    ) {
        this.webSocketSessionRegistry = webSocketSessionRegistry;
        this.startPracticeSessionUseCase = startPracticeSessionUseCase;
        this.cancelPracticeSessionUseCase = cancelPracticeSessionUseCase;
        this.finishPracticeSessionUseCase = finishPracticeSessionUseCase;
        this.findPracticeSessionByIdUseCase = findPracticeSessionByIdUseCase;
        this.objectMapper = objectMapper;
    }


    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {

        String email = (String) session.getAttributes().get("email");

        webSocketSessionRegistry.addSession(email, session);

        log.info("WebSocket connection established for user {}. Session ID: {}", email, session.getId());
    }


    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {

        log.info("WebSocket message received: {}", message.getPayload());

        // 1. Tratar JSON inválido
        PracticeSessionWebSocketMessage request;

        try {
            request = objectMapper.readValue(
                    message.getPayload(),
                    PracticeSessionWebSocketMessage.class
            );

        } catch (JacksonException exception) {
            session.sendMessage(new TextMessage(
                    objectMapper.writeValueAsString(
                            Map.of(
                                    "error", "INVALID_MESSAGE",
                                    "message", exception.getMessage()
                            )
                    )
            ));

            return;
        }

        String email = (String) session.getAttributes().get("email");

        // 2. Tratar sessão inexistente
        PracticeSessionDomain practiceSession;

        try {
            practiceSession = findPracticeSessionByIdUseCase.execute(
                    request.practiceSessionId()
            );

        } catch (PracticeSessionNotFoundException exception) {
            session.sendMessage(new TextMessage(
                    objectMapper.writeValueAsString(
                            Map.of(
                                    "error", "SESSION_NOT_FOUND",
                                    "message", exception.getMessage()
                            )
                    )
            ));

            return;
        }

        // 3. Verificar proprietário
        try {
            if (!practiceSession.getUser().getEmail().equals(email)) {
                throw new AccessDeniedException(
                        "You are not allowed to modify this practice session."
                );
            }

        } catch (AccessDeniedException exception) {
            log.warn("Unauthorized practice session attempt by user {}", email);

            session.sendMessage(new TextMessage(
                    objectMapper.writeValueAsString(
                            Map.of(
                                    "error", "FORBIDDEN",
                                    "message", exception.getMessage()
                            )
                    )
            ));

            return;
        }

        // 4. Executar ação e tratar estado inválido
        try {

            switch (request.action()) {
                case ACCEPT -> startPracticeSessionUseCase.execute(request.practiceSessionId());
                case CANCEL -> cancelPracticeSessionUseCase.execute(request.practiceSessionId());
                case FINISH -> finishPracticeSessionUseCase.execute(request.practiceSessionId());
            }

        } catch (InvalidPracticeSessionStateException exception) {
            log.warn("Invalid practice session state: {}", exception.getMessage());

            session.sendMessage(new TextMessage(
                    objectMapper.writeValueAsString(
                            Map.of(
                                    "error", "INVALID_SESSION_STATE",
                                    "message", exception.getMessage()
                            )
                    )
            ));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {

        String email = (String) session.getAttributes().get("email");

        webSocketSessionRegistry.removeSession(email, session);

        log.info("WebSocket connection closed for user {}. Session ID: {}", email, session.getId());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket transport error. Session ID: {}", session.getId(), exception);
    }
}
