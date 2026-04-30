package com.coopbank.transactions.api;

import com.coopbank.transactions.security.JwtService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Validated
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/token")
    public ResponseEntity<Map<String, String>> token(@RequestBody AuthRequest request) {
        // Simple demo auth for interview task.
        if (!"admin".equals(request.username()) || !"password".equals(request.password())) {
            return ResponseEntity.status(401).body(Map.of("error", "Invalid credentials"));
        }
        String token = jwtService.generateToken(request.username());
        return ResponseEntity.ok(Map.of("accessToken", token));
    }

    public record AuthRequest(
            @NotBlank(message = "username is required")
            String username,
            @NotBlank(message = "password is required")
            String password
    ) {
    }
}
