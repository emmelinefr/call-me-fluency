package dev.alexandraemmeline.call_me_fluency.Infrastructure.WebSocket;

import dev.alexandraemmeline.call_me_fluency.Core.UseCases.PracticeSession.CancelPracticeSessionUseCase;
import dev.alexandraemmeline.call_me_fluency.Core.UseCases.PracticeSession.FinishPracticeSessionUseCase;
import dev.alexandraemmeline.call_me_fluency.Core.UseCases.PracticeSession.StartPracticeSessionUseCase;
import dev.alexandraemmeline.call_me_fluency.Infrastructure.DTOs.PracticeSessionAction.PracticeSessionWebSocketMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;


@Component
@Slf4j
public class SessionWebSocketHandler extends TextWebSocketHandler {

    private final WebSocketSessionRegistry webSocketSessionRegistry;
    private final StartPracticeSessionUseCase startPracticeSessionUseCase;
    private final CancelPracticeSessionUseCase cancelPracticeSessionUseCase;
    private final FinishPracticeSessionUseCase finishPracticeSessionUseCase;
    private final ObjectMapper objectMapper;

    public SessionWebSocketHandler(WebSocketSessionRegistry webSocketSessionRegistry, StartPracticeSessionUseCase startPracticeSessionUseCase, CancelPracticeSessionUseCase cancelPracticeSessionUseCase, FinishPracticeSessionUseCase finishPracticeSessionUseCase, ObjectMapper objectMapper) {
        this.webSocketSessionRegistry = webSocketSessionRegistry;
        this.startPracticeSessionUseCase = startPracticeSessionUseCase;
        this.cancelPracticeSessionUseCase = cancelPracticeSessionUseCase;
        this.finishPracticeSessionUseCase = finishPracticeSessionUseCase;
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

        PracticeSessionWebSocketMessage request =
                objectMapper.readValue(
                        message.getPayload(),
                        PracticeSessionWebSocketMessage.class
                );

        switch (request.action()) {
            case ACCEPT -> startPracticeSessionUseCase.execute(request.practiceSessionId());
            case CANCEL -> cancelPracticeSessionUseCase.execute(request.practiceSessionId());
            case FINISH -> finishPracticeSessionUseCase.execute(request.practiceSessionId());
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
