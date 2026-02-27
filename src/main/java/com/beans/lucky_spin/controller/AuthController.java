package com.beans.lucky_spin.controller;

import com.beans.lucky_spin.dto.request.auth.LoginRequest;
import com.beans.lucky_spin.dto.request.auth.RegisterRequest;
import com.beans.lucky_spin.dto.response.ApiResponse;
import com.beans.lucky_spin.dto.response.AuthResponse;
import com.beans.lucky_spin.service.IAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("api/v1/auth")
@CrossOrigin("*")
@RequiredArgsConstructor
public class AuthController {

    private final IAuthService iAuthService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest request) {
        AuthResponse response = iAuthService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = iAuthService.register(request);
        return ResponseEntity.ok(ApiResponse.success("Registration successful", response));
    }


}
