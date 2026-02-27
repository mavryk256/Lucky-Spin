package com.beans.lucky_spin.service.impl;

import com.beans.lucky_spin.dto.request.auth.LoginRequest;
import com.beans.lucky_spin.dto.request.auth.RegisterRequest;
import com.beans.lucky_spin.dto.response.AuthResponse;
import com.beans.lucky_spin.exception.DuplicateResourceException;
import com.beans.lucky_spin.exception.InvalidCredentialsException;
import com.beans.lucky_spin.exception.ResourceNotFoundException;
import com.beans.lucky_spin.mapper.UserMapper;
import com.beans.lucky_spin.model.Role;
import com.beans.lucky_spin.model.User;
import com.beans.lucky_spin.repository.IUserRepository;
import com.beans.lucky_spin.service.IAuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements IAuthService {

    private final IUserRepository iUserRepository;

    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

//    @Value("${app.reset.token.expiration}")
//    private long resetTokenExpiration;

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        User user = iUserRepository.findByEmailOrUsername(
                        request.getUsername(),
                        request.getUsername()
                )
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));

        validateUserStatus(user);
        iUserRepository.save(user);

        String token = jwtService.generateToken(
                user.getEmail(),
                List.of("ROLE_" + user.getRole().name())
        );

        log.info("User logged in: {}", user.getEmail());
        return new AuthResponse(token, userMapper.toResponse(user));
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        validateDuplicateUser(request.getEmail(), request.getUsername());
        User newUser = User.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .freeSpins(5)
                .paidSpins(0)
                .role(Role.USER)
                .isActive(true)
                .build();

        iUserRepository.save(newUser);
        String token = jwtService.generateToken(newUser.getEmail(),
                List.of("ROLE_" + Role.USER.name()));
        log.info("User {} register successfully", newUser.getEmail());

        return new AuthResponse(token, userMapper.toResponse(newUser));
    }


    private void validateUserStatus(User user) {
        if (!user.isActive()) {
            throw new InvalidCredentialsException(
                    "Tài khoản chưa được xác thực. Vui lòng kiểm tra email để xác thực tài khoản");
        }
    }

    public void validateDuplicateUser(String email, String username) {
        validateDuplicateEmail(email);
        validateDuplicateUsername(username);

    }

    public void validateDuplicateEmail(String email) {
        if (iUserRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email đã được sử dụng");
        }
    }

    public void validateDuplicateUsername(String username) {
        if (iUserRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Tên đăng nhập đã được sử dụng");
        }
    }
}
