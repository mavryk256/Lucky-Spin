package com.beans.lucky_spin.dto.response;

import com.beans.lucky_spin.model.RewardTier;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class LatestWinnerResponse {
    private Long userId;
    private String username;
    private String rewardName;
    private String rewardSku;
    private RewardTier rewardTier;
    private String rewardTierDisplay;
    @JsonFormat(pattern = "yyyy-MM-dd hh:mm:ss")
    private LocalDateTime wonAt;
}