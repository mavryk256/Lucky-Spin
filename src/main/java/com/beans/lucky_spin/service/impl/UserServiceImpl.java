package com.beans.lucky_spin.service.impl;

import com.beans.lucky_spin.dto.request.user.ChangePasswordRequest;
import com.beans.lucky_spin.dto.request.user.UpdateUserRequest;
import com.beans.lucky_spin.dto.request.user.UserFilterRequest;
import com.beans.lucky_spin.dto.response.UserResponse;
import com.beans.lucky_spin.dto.response.UserStatisticsResponse;
import com.beans.lucky_spin.exception.DuplicateResourceException;
import com.beans.lucky_spin.exception.InvalidCredentialsException;
import com.beans.lucky_spin.exception.ResourceNotFoundException;
import com.beans.lucky_spin.mapper.UserMapper;
import com.beans.lucky_spin.model.User;
import com.beans.lucky_spin.repository.IUserRankingRepository;
import com.beans.lucky_spin.repository.IUserRepository;
import com.beans.lucky_spin.service.IUserService;
import com.beans.lucky_spin.specification.UserSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements IUserService {

    private final IUserRepository userRepository;
    private final IUserRankingRepository userRankingRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public Page<UserResponse> getAllUsers(UserFilterRequest filter, Pageable pageable) {
        log.info("Fetching users with filter: {}", filter);

        Page<User> userPage = userRepository.findAll(
                UserSpecification.filterUsers(filter),
                pageable
        );

        Page<UserResponse> responsePage = userPage.map(userMapper::toResponse);

        log.info("Found {} users, page {}/{}",
                userPage.getTotalElements(),
                userPage.getNumber() + 1,
                userPage.getTotalPages());

        return responsePage;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getProfile(String email) {
        User user = findUserByEmail(email);
        log.info("Retrieved profile for user: {}", email);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = findUserById(id);
        log.info("Retrieved user by ID: {}", id);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUser(UpdateUserRequest request, String email) {
        User user = findUserByEmail(email);

        boolean isUpdated = false;

        if (request.getUsername() != null && !request.getUsername().isBlank()
                && !request.getUsername().equals(user.getUsername())) {
            validateUsernameNotExists(request.getUsername(), user.getId());
            user.setUsername(request.getUsername());
            isUpdated = true;
        }

        if (request.getEmail() != null && !request.getEmail().isBlank()
                && !request.getEmail().equals(user.getEmail())) {
            validateEmailNotExists(request.getEmail(), user.getId());
            user.setEmail(request.getEmail());
            isUpdated = true;
        }

        if (isUpdated) {
            userRepository.save(user);
            log.info("Updated user: {}", user.getEmail());
        } else {
            log.info("No changes detected for user: {}", email);
        }

        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request, String email) {
        User user = findUserByEmail(email);
        validatePassword(request, user.getPassword());
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        log.info("Password changed successfully for user: {}", email);
    }

    private void validatePassword(ChangePasswordRequest request, String oldPassword) {
        if (!passwordEncoder.matches(request.getOldPassword(), oldPassword)) {
            log.warn("Invalid old password for user");
            throw new InvalidCredentialsException("Mật khẩu cũ không chính xác");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            log.warn("Password confirmation mismatch for user");
            throw new InvalidCredentialsException("Mật khẩu xác nhận không khớp");
        }

        if (request.getOldPassword().equals(request.getNewPassword())) {
            log.warn("New password same as old password for user");
            throw new InvalidCredentialsException("Mật khẩu mới phải khác mật khẩu cũ");
        }
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = findUserById(id);
        user.setActive(false);
        userRepository.save(user);
        log.info("User deactivated: ID={}", id);
    }

    @Override
    @Transactional
    public UserResponse activeUser(Long id) {
        User user = findUserById(id);
        user.setActive(true);
        userRepository.save(user);
        log.info("User activated: ID={}", id);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserStatisticsResponse getUserStatistics(String email) {
        User user = findUserByEmail(email);

        int totalSpinsCompleted = user.getSpinHistories().size();
        int totalRewardsWon = user.getAllRewardsWon().size();

        long rankPosition = userRankingRepository.findAll().stream()
                .filter(ranking -> ranking.getTotalSpins() > totalSpinsCompleted)
                .count() + 1;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String memberSince = user.getCreatedAt().format(formatter);

        return UserStatisticsResponse.builder()
                .totalSpins(totalSpinsCompleted)
                .freeSpins(user.getFreeSpins())
                .paidSpins(user.getPaidSpins())
                .totalRewardsWon(totalRewardsWon)
                .rankPosition((int) rankPosition)
                .memberSince(memberSince)
                .build();
    }


    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy user với ID: " + id));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy user với email: " + email));
    }

    private void validateUsernameNotExists(String username, Long excludeUserId) {
        userRepository.findByUsername(username).ifPresent(existingUser -> {
            if (!existingUser.getId().equals(excludeUserId)) {
                throw new DuplicateResourceException("Username đã tồn tại");
            }
        });
    }

    private void validateEmailNotExists(String email, Long excludeUserId) {
        userRepository.findByEmail(email).ifPresent(existingUser -> {
            if (!existingUser.getId().equals(excludeUserId)) {
                throw new DuplicateResourceException("Email đã tồn tại");
            }
        });
    }

}