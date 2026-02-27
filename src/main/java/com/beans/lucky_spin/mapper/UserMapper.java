package com.beans.lucky_spin.mapper;

import com.beans.lucky_spin.dto.response.UserResponse;
import com.beans.lucky_spin.model.SpinHistory;
import com.beans.lucky_spin.model.User;
import com.beans.lucky_spin.repository.ISpinHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final ISpinHistoryRepository iSpinHistoryRepository;
    private final SpinHistoryMapper spinHistoryMapper;

    public UserResponse toResponse(User user) {

        List<SpinHistory> spinHistories = iSpinHistoryRepository
                .findTop15ByUser_IdOrderBySpinDateDesc(user.getId());

        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .username(user.getUsername())
                .totalSpins(user.getTotalSpins())
                .role(user.getRole().name())
                .createdAt(user.getCreatedAt())
                .spinHistories(spinHistoryMapper.toResponseList(spinHistories))
                .build();
    }

    public List<UserResponse> toResponseList(List<User> users) {
        if (users == null || users.isEmpty()) {
            return List.of();
        }

        return users.stream()
                .map(this::toResponse)
                .toList();
    }
}