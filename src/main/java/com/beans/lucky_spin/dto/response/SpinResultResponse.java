package com.beans.lucky_spin.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpinResultResponse {

    private List<RewardResponse> rewards;
    private int remainingFreeSpins;
    private int remainingPaidSpins;
    private int totalSpinsUsed;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime spinTime;
}