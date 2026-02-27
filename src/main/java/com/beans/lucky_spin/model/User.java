package com.beans.lucky_spin.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "username", nullable = false, unique = true)
    private String username;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "password", nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    @Builder.Default
    private Role role = Role.USER;

    @Column(name = "free_spins", nullable = false)
    @Builder.Default
    private int freeSpins = 5;

    @Column(name = "paid_spins", nullable = false)
    @Builder.Default
    private int paidSpins = 0;

    @Column(name = "last_free_spin_date")
    private LocalDate lastFreeSpinDate;

    @Column(name = "is_active")
    @Builder.Default
    private boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SpinHistory> spinHistories = new ArrayList<>();

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private UserRanking userRanking;

    public void addSpinHistory(SpinHistory spinHistory) {
        spinHistories.add(spinHistory);
        spinHistory.setUser(this);
    }

    public void removeSpinHistory(SpinHistory spinHistory) {
        spinHistories.remove(spinHistory);
        spinHistory.setUser(null);
    }

    public int getTotalSpins() {
        return freeSpins + paidSpins;
    }

    public List<Reward> getAllRewardsWon() {
        return spinHistories.stream()
                .map(SpinHistory::getReward)
                .toList();
    }

    public void decrementFreeSpins(int count) {
        if (freeSpins < count) {
            throw new IllegalStateException("Not enough free spins");
        }
        freeSpins -= count;
    }

    public void decrementPaidSpins(int count) {
        if (paidSpins < count) {
            throw new IllegalStateException("Not enough paid spins");
        }
        paidSpins -= count;
    }

    public void addFreeSpins(int count) {
        int maxFreeSpins = 50;
        freeSpins = Math.min(freeSpins + count, maxFreeSpins);
    }

    public void addPaidSpins(int count) {
        paidSpins += count;
    }
}