package com.beans.lucky_spin.dto.response;

import com.beans.lucky_spin.model.RewardTier;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class WinnerNotification {

    private String username;
    private String rewardName;
    private String rewardTierDisplay;
    private RewardTier rewardTier;
    private LocalDateTime wonAt;
}