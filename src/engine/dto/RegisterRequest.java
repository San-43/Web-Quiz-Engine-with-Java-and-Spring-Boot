package engine.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(@NotEmpty @Email @Pattern(regexp = ".+@.+\\..+") String email, @NotEmpty @Size(min = 5) String password) {
}
