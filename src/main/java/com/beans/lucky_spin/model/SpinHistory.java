package com.beans.lucky_spin.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "spin_histories")
public class SpinHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reward_id", nullable = false)
    private Reward reward;

    @Enumerated(EnumType.STRING)
    @Column(name = "spin_type", nullable = false)
    private SpinType spinType;

    @Column(name = "spin_date", nullable = false)
    @CreationTimestamp
    private LocalDateTime spinDate;

    public Long getUserId() {
        return user != null ? user.getId() : null;
    }

    public Long getRewardId() {
        return reward != null ? reward.getId() : null;
    }

    public String getUserUsername() {
        return user != null ? user.getUsername() : null;
    }

    public String getRewardName() {
        return reward != null ? reward.getName() : null;
    }

    public String getRewardSku() {
        return reward != null ? reward.getSku() : null;
    }

    public RewardTier getRewardTier() {
        return reward != null ? reward.getTier() : null;
    }
}