package com.beans.lucky_spin.repository;

import com.beans.lucky_spin.model.RewardTier;
import com.beans.lucky_spin.model.SpinHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ISpinHistoryRepository extends JpaRepository<SpinHistory, Long> {

    @Query("SELECT COUNT(sh) FROM SpinHistory sh WHERE sh.reward.id = :rewardId")
    long countByRewardId(@Param("rewardId") Long rewardId);

    List<SpinHistory> findTop15ByUser_IdOrderBySpinDateDesc(Long userId);

    @Query("SELECT sh FROM SpinHistory sh " +
            "JOIN FETCH sh.user u " +
            "JOIN FETCH sh.reward r " +
            "WHERE r.tier = :tier " +
            "ORDER BY sh.spinDate DESC")
    List<SpinHistory> findLatestByRewardTier(
            @Param("tier") RewardTier tier,
            org.springframework.data.domain.Pageable pageable);

    /**
     * Tìm một SpinHistory kèm eager-load user + reward (dùng khi update realtime).
     */
    @Query("SELECT sh FROM SpinHistory sh " +
            "JOIN FETCH sh.user u " +
            "JOIN FETCH sh.reward r " +
            "WHERE sh.id = :id")
    Optional<SpinHistory> findByIdWithDetails(@Param("id") Long id);
}