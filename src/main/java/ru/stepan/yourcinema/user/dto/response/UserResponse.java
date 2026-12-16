package ru.stepan.yourcinema.user.dto.response;

import ru.stepan.yourcinema.user.entity.Role;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String surname,
        String email,
        String city,
        Role role
) {
}
