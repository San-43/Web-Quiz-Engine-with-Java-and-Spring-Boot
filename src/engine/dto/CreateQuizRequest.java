package engine.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public record CreateQuizRequest(@NotBlank @Size(max = 100) String title, @NotBlank String text, @NotNull @Size(min=2) List<String> options, Set<Integer> answer) {
}