package com.beans.lucky_spin.model;

import lombok.Getter;

@Getter
public enum RewardTier {
    FIRST_PRIZE("Giải Nhất", 1),
    SECOND_PRIZE("Giải Nhì", 2),
    THIRD_PRIZE("Giải Ba", 3),
    SPECIAL("Giải Đặc Biệt", 4),
    ENCOURAGEMENT("Giải Khuyến Khích", 5),
    CONSOLATION("Khác", 6);

    private final String displayName;
    private final int order;

    RewardTier(String displayName, int order) {
        this.displayName = displayName;
        this.order = order;
    }
}