package com.beans.lucky_spin.mapper;

import com.beans.lucky_spin.dto.response.RewardResponse;
import com.beans.lucky_spin.model.Reward;
import com.beans.lucky_spin.model.RewardTier;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RewardMapper {

    public RewardResponse toResponse(Reward reward) {
        String tier = reward.getTier() == RewardTier.CONSOLATION
                ? null : reward.getTier().getDisplayName();

        return RewardResponse.builder()
                .id(reward.getId())
                .sku(reward.getSku())
                .name(reward.getName())
                .tier(tier)
                .quantity(reward.getQuantity())
                .build();
    }

    public List<RewardResponse> toResponseList(List<Reward> rewards) {
        if (rewards == null || rewards.isEmpty()) {
            return List.of();
        }

        return rewards.stream()
                .map(this::toResponse)
                .toList();
    }
}