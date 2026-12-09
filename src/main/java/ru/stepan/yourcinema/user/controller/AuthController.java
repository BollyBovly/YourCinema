package ru.stepan.yourcinema.user.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.stepan.yourcinema.user.dto.RegisterRequest;
import ru.stepan.yourcinema.user.dto.UserResponse;
import ru.stepan.yourcinema.user.service.UserService;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
            @Valid @RequestBody RegisterRequest registerRequest
    ) {
        UserResponse userDto = userService.register(registerRequest);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userDto);
    }
}
