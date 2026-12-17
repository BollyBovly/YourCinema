package ru.stepan.yourcinema.user.facade;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.stepan.yourcinema.user.entity.User;
import ru.stepan.yourcinema.user.repository.UserRepository;

import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserFacade {
    private final UserRepository userRepository;

    public UUID getUserIdByEmail(String email) {
        String cleanEmail = email.strip().toLowerCase(Locale.ROOT);
        return userRepository.findByEmail(cleanEmail)
                .map(User::getId)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
    }
}
