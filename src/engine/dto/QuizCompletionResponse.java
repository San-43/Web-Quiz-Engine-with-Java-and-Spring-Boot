package engine.dto;

import java.time.LocalDateTime;

public record QuizCompletionResponse(Long id, LocalDateTime completedAt) {
}
