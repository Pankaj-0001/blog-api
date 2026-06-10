package com.blogapi.controller;

import com.blogapi.dto.BlogDto;
import com.blogapi.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<BlogDto.AuthResponse> register(@Valid @RequestBody BlogDto.RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    public ResponseEntity<BlogDto.AuthResponse> login(@Valid @RequestBody BlogDto.LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
