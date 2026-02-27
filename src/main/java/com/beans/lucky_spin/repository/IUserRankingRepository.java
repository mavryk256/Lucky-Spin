package com.beans.lucky_spin.repository;

import com.beans.lucky_spin.model.UserRanking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface IUserRankingRepository extends JpaRepository<UserRanking, Long> {
    Optional<UserRanking> findByUserId(Long userId);

    @Query("SELECT ur FROM UserRanking ur ORDER BY ur.totalSpins DESC")
    List<UserRanking> findAllOrderByTotalSpinsDesc();

    @Query("SELECT ur FROM UserRanking ur ORDER BY ur.totalSpins DESC")
    List<UserRanking> findTopRankings(int limit);
}