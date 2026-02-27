package com.beans.lucky_spin.service;

import com.beans.lucky_spin.dto.request.user.ChangePasswordRequest;
import com.beans.lucky_spin.dto.request.user.UpdateUserRequest;
import com.beans.lucky_spin.dto.request.user.UserFilterRequest;
import com.beans.lucky_spin.dto.response.UserResponse;
import com.beans.lucky_spin.dto.response.UserStatisticsResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IUserService {


    Page<UserResponse> getAllUsers(UserFilterRequest filter, Pageable pageable);

    UserResponse getProfile(String email);

    UserResponse getUserById(Long id);

    UserResponse updateUser(UpdateUserRequest request, String email);

    void changePassword(ChangePasswordRequest request, String email);

    void deleteUser(Long id);

    UserResponse activeUser(Long id);

    UserStatisticsResponse getUserStatistics(String email);
}