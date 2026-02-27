package com.beans.lucky_spin.controller;

import com.beans.lucky_spin.dto.request.user.ChangePasswordRequest;
import com.beans.lucky_spin.dto.request.user.UpdateUserRequest;
import com.beans.lucky_spin.dto.request.user.UserFilterRequest;
import com.beans.lucky_spin.dto.response.ApiResponse;
import com.beans.lucky_spin.dto.response.UserResponse;
import com.beans.lucky_spin.dto.response.UserStatisticsResponse;
import com.beans.lucky_spin.model.Role;
import com.beans.lucky_spin.service.IUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Slf4j
public class UserController {

    private final IUserService iUserService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Boolean isActive,
            Pageable pageable) {

        UserFilterRequest filter = UserFilterRequest.builder()
                .keyword(keyword)
                .role(role != null ? role : Role.USER.name())
                .isActive(isActive != null ? isActive : true)
                .build();

        Page<UserResponse> response = iUserService.getAllUsers(filter, pageable);

        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách user thành công", response));
    }


    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getProfile(Authentication authentication) {
        String email = authentication.getName();
        UserResponse response = iUserService.getProfile(email);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin cá nhân thành công", response));
    }


    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable Long id) {
        UserResponse response = iUserService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin user thành công", response));
    }


    @PutMapping("/me")
    public ResponseEntity<ApiResponse> updateProfile(
            @RequestBody @Valid UpdateUserRequest request,
            Authentication authentication) {
        String email = authentication.getName();
        UserResponse response = iUserService.updateUser(request, email);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật thông tin thành công", response));
    }


    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse> changePassword(
            @RequestBody @Valid ChangePasswordRequest request,
            Authentication authentication) {
        String email = authentication.getName();
        iUserService.changePassword(request, email);
        return ResponseEntity.ok(ApiResponse.success("Đổi mật khẩu thành công", null));
    }


    @GetMapping("/me/statistics")
    public ResponseEntity<ApiResponse> getUserStatistics(Authentication authentication) {
        String email = authentication.getName();
        UserStatisticsResponse response = iUserService.getUserStatistics(email);
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê thành công", response));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id) {
        iUserService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("Vô hiệu hóa user thành công", null));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> activateUser(@PathVariable Long id) {
        UserResponse response = iUserService.activeUser(id);
        return ResponseEntity.ok(ApiResponse.success("Kích hoạt user thành công", response));
    }

}