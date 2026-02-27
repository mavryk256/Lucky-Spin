package com.beans.lucky_spin.service;

import com.beans.lucky_spin.dto.request.reward.AddRewardRequest;
import com.beans.lucky_spin.dto.request.reward.RewardFilterRequest;
import com.beans.lucky_spin.dto.request.reward.UpdateRewardRequest;
import com.beans.lucky_spin.dto.response.RewardResponse;
import com.beans.lucky_spin.dto.response.RewardStatisticsResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface IRewardService {

    Page<RewardResponse> getAllRewards(RewardFilterRequest filter, Pageable pageable);

    List<RewardResponse> getActiveRewards();

    RewardResponse getRewardById(Long id);

    RewardResponse addNewReward(AddRewardRequest request);

    RewardResponse updateReward(Long id, UpdateRewardRequest request);

    void deleteReward(Long id);

    RewardResponse activeReward(Long id);

    RewardStatisticsResponse getRewardStatistics();

    BigDecimal getAllRemainingWeight();
}