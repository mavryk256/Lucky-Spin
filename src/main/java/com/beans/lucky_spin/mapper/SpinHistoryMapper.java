package com.beans.lucky_spin.mapper;

import com.beans.lucky_spin.dto.response.SpinHistoryResponse;
import com.beans.lucky_spin.model.RewardTier;
import com.beans.lucky_spin.model.SpinHistory;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SpinHistoryMapper {

    public SpinHistoryResponse toResponse(SpinHistory spinHistory) {
        String tier = spinHistory.getRewardTier() != null
                ? spinHistory.getRewardTier().getDisplayName()
                : null;

        if (RewardTier.CONSOLATION.getDisplayName().equals(tier)) {
            tier = null;
        }
        return SpinHistoryResponse.builder()
                .id(spinHistory.getRewardId())
                .sku(spinHistory.getRewardSku())
                .name(spinHistory.getRewardName())
                .tier(tier)
                .spinDate(spinHistory.getSpinDate())
                .build();
    }

    public List<SpinHistoryResponse> toResponseList(List<SpinHistory> spinHistories) {
        if (spinHistories == null || spinHistories.isEmpty()) {
            return List.of();
        }

        return spinHistories.stream()
                .map(this::toResponse)
                .toList();
    }
}