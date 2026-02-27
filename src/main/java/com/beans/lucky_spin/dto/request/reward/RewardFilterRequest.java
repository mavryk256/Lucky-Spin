package com.beans.lucky_spin.dto.request.reward;

import com.beans.lucky_spin.model.RewardTier;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RewardFilterRequest {

    private String keyword;
    private RewardTier tier;
    private Boolean isActive;
    private BigDecimal minWeight;
    private BigDecimal maxWeight;

}