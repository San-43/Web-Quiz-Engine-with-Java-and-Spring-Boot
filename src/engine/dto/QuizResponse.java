package engine.dto;

import java.util.List;

public record QuizResponse(long id, String title, String text, List<String> options) {
}