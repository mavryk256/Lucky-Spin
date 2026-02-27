package com.beans.lucky_spin.service;

import com.beans.lucky_spin.dto.request.auth.LoginRequest;
import com.beans.lucky_spin.dto.request.auth.RegisterRequest;
import com.beans.lucky_spin.dto.response.AuthResponse;

public interface IAuthService {
    AuthResponse login(LoginRequest request);

    AuthResponse register(RegisterRequest request);
}
