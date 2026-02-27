package com.beans.lucky_spin.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RewardStatisticsResponse {

    private long totalRewards;
    private long activeRewards;
    private long inactiveRewards;
    private BigDecimal totalWeight;
    private Map<String, Long> rewardsByTier;
    private Map<String, Long> mostWonRewards;
}