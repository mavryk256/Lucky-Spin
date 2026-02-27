package com.beans.lucky_spin.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserStatisticsResponse {

    private int totalSpins;
    private int freeSpins;
    private int paidSpins;
    private int totalRewardsWon;
    private int rankPosition;
    private String memberSince;
}