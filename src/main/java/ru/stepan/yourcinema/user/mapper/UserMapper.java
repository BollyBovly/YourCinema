package ru.stepan.yourcinema.user.mapper;

import lombok.experimental.UtilityClass;
import ru.stepan.yourcinema.user.dto.response.UserResponse;
import ru.stepan.yourcinema.user.entity.User;

@UtilityClass
public class UserMapper {
    public static UserResponse toDto(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getSurname(),
                user.getEmail(),
                user.getCity(),
                user.getRole()
        );
    }
}
