package ru.stepan.yourcinema.user.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import ru.stepan.yourcinema.user.validation.PasswordByteLength;

public record RegisterRequest(
        @NotBlank
        @Size(max = 255)
        String name,
        @NotBlank
        @Size(max = 255)
        String surname,
        @NotBlank(message = "Email is required")
        @Email(message = "Please provide a valid email address")
        @Size(max = 255)
        String email,
        @Size(max = 255)
        String city,
        @PasswordByteLength
        @NotBlank
        @Size(min = 8, message = "Password must be at least 8 characters long")
        String password
) {
}
