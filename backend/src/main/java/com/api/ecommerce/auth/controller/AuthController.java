package com.api.ecommerce.auth.controller;

import com.api.ecommerce.auth.dto.LoginRequest;
import com.api.ecommerce.auth.dto.LoginResponse;
import com.api.ecommerce.auth.dto.RegisterRequest;
import com.api.ecommerce.auth.service.AuthService;
import com.api.ecommerce.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<String>> register(
            @RequestBody @Valid RegisterRequest request) {

        authService.register(request);

        return ResponseEntity.ok(new ApiResponse<>(true, "User registered successfully", null));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request){
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(
                new ApiResponse<LoginResponse>(
                        true,
                        "user logged in successfully",
                        response
                )
        );
    }
}