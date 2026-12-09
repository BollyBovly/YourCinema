package ru.stepan.yourcinema.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.stepan.yourcinema.user.exceptions.EmailAlreadyExistsException;
import ru.stepan.yourcinema.user.dto.RegisterRequest;
import ru.stepan.yourcinema.user.dto.UserResponse;
import org.hibernate.exception.ConstraintViolationException;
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
        String cleanEmail = registerRequest.email().toLowerCase(Locale.ROOT).strip();

        if (userRepository.existsByEmail(cleanEmail)) {
            throw new EmailAlreadyExistsException(registerRequest.email());
        }

        String passwordHash = passwordEncoder.encode(registerRequest.password());
        User user = new User(
                registerRequest.name(), registerRequest.surname(),
                cleanEmail, registerRequest.city(), passwordHash);
        try {
            user = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            if (isEmailConstraintViolation(e)) {
                throw new EmailAlreadyExistsException(registerRequest.email());
            }
            throw e;
        }
        return UserMapper.toDto(user);
    }

    private boolean isEmailConstraintViolation(Throwable e) {
        while (e != null) {
            if (e instanceof ConstraintViolationException violation) {
                return "users_email_key".equals(violation.getConstraintName());
            }
            e = e.getCause();
        }
        return false;
    }
}
