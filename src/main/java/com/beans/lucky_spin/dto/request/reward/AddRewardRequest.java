package com.beans.lucky_spin.dto.request.reward;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class AddRewardRequest {
    @NotBlank(message = "Tên giải thưởng không được để trống")
    private String name;
    private BigDecimal weight;
    @NotBlank(message = "Hạng giải thưởng ko để trống")
    private String tier;
    private Integer quantity;
}
