package ru.stepan.yourcinema.user.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ru.stepan.yourcinema.user.dto.request.RegisterRequest;
import ru.stepan.yourcinema.user.dto.response.UserResponse;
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

    @GetMapping("/me")
    public ResponseEntity<String> profile(
            Authentication authentication
    ) {
        return ResponseEntity.ok(authentication.getName());
    }
}
