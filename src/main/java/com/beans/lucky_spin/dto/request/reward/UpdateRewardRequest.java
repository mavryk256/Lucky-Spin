package com.beans.lucky_spin.dto.request.reward;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class UpdateRewardRequest {
    private String name;
    private BigDecimal weight;
    
}
