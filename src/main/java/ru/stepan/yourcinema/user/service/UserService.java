package ru.stepan.yourcinema.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.stepan.yourcinema.user.exceptions.EmailAlreadyExistsException;
import ru.stepan.yourcinema.user.dto.RegisterRequest;
import ru.stepan.yourcinema.user.dto.UserResponse;
import ru.stepan.yourcinema.user.entity.User;
import ru.stepan.yourcinema.user.mapper.UserMapper;
import ru.stepan.yourcinema.user.repository.UserRepository;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserResponse register(RegisterRequest registerRequest) {
        String correctEmail = registerRequest.email().toLowerCase(Locale.ROOT).strip();

        if (userRepository.existsByEmail(correctEmail)) {
            throw new EmailAlreadyExistsException(registerRequest.email());
        }
        String passwordHash = passwordEncoder.encode(registerRequest.password());

        User userSaved = userRepository.save(new User(
                registerRequest.name(), registerRequest.surname(),
                correctEmail, registerRequest.city(), passwordHash));

        return UserMapper.toDto(userSaved);
    }
}
