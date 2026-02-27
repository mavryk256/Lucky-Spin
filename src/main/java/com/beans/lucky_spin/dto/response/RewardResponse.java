package com.beans.lucky_spin.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RewardResponse {
    private Long id;
    private String sku;
    private String name;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String tier;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer quantity;
}