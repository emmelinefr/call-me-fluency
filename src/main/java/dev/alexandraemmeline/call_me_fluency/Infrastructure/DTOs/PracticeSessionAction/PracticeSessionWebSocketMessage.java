package dev.alexandraemmeline.call_me_fluency.Infrastructure.DTOs.PracticeSessionAction;

public record PracticeSessionWebSocketMessage(

        PracticeSessionAction action,
        Long practiceSessionId

) {
}
