package com.beans.lucky_spin.service.impl;

import com.beans.lucky_spin.dto.request.reward.AddRewardRequest;
import com.beans.lucky_spin.dto.request.reward.RewardFilterRequest;
import com.beans.lucky_spin.dto.request.reward.UpdateRewardRequest;
import com.beans.lucky_spin.dto.response.RewardResponse;
import com.beans.lucky_spin.dto.response.RewardStatisticsResponse;
import com.beans.lucky_spin.exception.ResourceNotFoundException;
import com.beans.lucky_spin.mapper.RewardMapper;
import com.beans.lucky_spin.model.Reward;
import com.beans.lucky_spin.model.RewardTier;
import com.beans.lucky_spin.repository.IRewardRepository;
import com.beans.lucky_spin.repository.ISpinHistoryRepository;
import com.beans.lucky_spin.service.IRewardService;
import com.beans.lucky_spin.specification.RewardSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RewardServiceImpl implements IRewardService {

    private final IRewardRepository iRewardRepository;
    private final ISpinHistoryRepository spinHistoryRepository;
    private final RewardMapper rewardMapper;

    private static final BigDecimal MAX_TOTAL_WEIGHT = BigDecimal.valueOf(100);

    @Override
    @Transactional(readOnly = true)
    public Page<RewardResponse> getAllRewards(RewardFilterRequest filter, Pageable pageable) {
        log.info("Fetching rewards with filter: {}", filter);

        Page<Reward> rewardPage = iRewardRepository.findAll(
                RewardSpecification.filterRewards(filter),
                pageable
        );

        Page<RewardResponse> responsePage = rewardPage.map(rewardMapper::toResponse);

        log.info("Found {} rewards, page {}/{}",
                rewardPage.getTotalElements(),
                rewardPage.getNumber() + 1,
                rewardPage.getTotalPages());

        return responsePage;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RewardResponse> getActiveRewards() {
        List<Reward> activeRewards = iRewardRepository.findByIsActiveTrue();
        log.info("Retrieved {} active rewards", activeRewards.size());
        return rewardMapper.toResponseList(activeRewards);
    }

    @Override
    @Transactional(readOnly = true)
    public RewardResponse getRewardById(Long id) {
        Reward reward = findRewardById(id);
        log.info("Retrieved reward by ID: {}", id);
        return rewardMapper.toResponse(reward);
    }

    @Override
    @Transactional
    public RewardResponse addNewReward(AddRewardRequest request) {

        String newSku = generateSkuReward();

        boolean isFallback = request.getTier().equals(RewardTier.CONSOLATION.name());

        BigDecimal rewardWeight = request.getWeight() != null ? request.getWeight() : BigDecimal.ZERO;
        if (isFallback) {
            rewardWeight = MAX_TOTAL_WEIGHT.subtract(calculateTotalWeight());
        }
        validateNewWeight(rewardWeight);

        Reward newReward = Reward.builder()
                .sku(newSku)
                .name(request.getName())
                .weight(rewardWeight)
                .tier(RewardTier.valueOf(request.getTier().trim().toUpperCase()))
                .quantity(request.getQuantity() != null ? request.getQuantity() : null)
                .isFallback(isFallback)
                .isActive(true)
                .build();

        validateNewWeight(rewardWeight);

        iRewardRepository.save(newReward);
        log.info("Reward created successfully: ID={}, SKU={}", newReward.getId(), newReward.getSku());

        return rewardMapper.toResponse(newReward);
    }

    @Override
    @Transactional
    public RewardResponse updateReward(Long id, UpdateRewardRequest request) {
        Reward reward = findRewardById(id);
        boolean isUpdated = false;

        if (request.getName() != null && !request.getName().isBlank()
                && !request.getName().equals(reward.getName())) {
            reward.setName(request.getName());
            isUpdated = true;
        }

        if (request.getWeight() != null && !request.getWeight().equals(reward.getWeight())) {
            validateWeight(request.getWeight());

            BigDecimal weightDiff = request.getWeight().subtract(reward.getWeight());
            validateNewWeight(weightDiff);

            reward.setWeight(request.getWeight());
            isUpdated = true;
        }

        if (isUpdated) {
            iRewardRepository.save(reward);
            log.info("Reward updated successfully: ID={}", id);
        } else {
            log.info("No changes detected for reward ID={}", id);
        }

        return rewardMapper.toResponse(reward);
    }

    @Override
    @Transactional
    public void deleteReward(Long id) {
        Reward deletedReward = findRewardById(id);

        long usageCount = spinHistoryRepository.countByRewardId(id);
        if (usageCount > 0) {
            log.warn("Cannot delete reward with spin history: ID={}, usages={}", id, usageCount);
            throw new IllegalStateException(
                    "Không thể xóa giải thưởng đã được sử dụng trong lịch sử quay");
        }

//        reward.setIsActive(false);
//        iRewardRepository.save(reward);

        Reward unluckyReward = findUnluckyReward();
        BigDecimal unluckyRewardWeight = unluckyReward != null ? unluckyReward.getWeight() : null;
        if (unluckyReward != null) {
            unluckyReward.setWeight(unluckyRewardWeight.add(deletedReward.getWeight()));
            iRewardRepository.save(unluckyReward);
        }

        iRewardRepository.delete(deletedReward);
        log.info("Reward deleted successfully: ID={}, SKU={}", id, deletedReward.getSku());
    }

    @Override
    @Transactional
    public RewardResponse activeReward(Long id) {
        Reward reward = findRewardById(id);
        reward.setIsActive(!reward.getIsActive());

        Reward unluckyReward = findUnluckyReward();
        BigDecimal unluckyRewardWeight = unluckyReward != null ? unluckyReward.getWeight() : null;
        if (reward.getIsActive() == false) {
            if (unluckyReward != null) {
                unluckyReward.setWeight(unluckyRewardWeight.add(reward.getWeight()));
                iRewardRepository.save(unluckyReward);
            }
        } else {
            if (unluckyReward != null) {
                unluckyReward.setWeight(unluckyRewardWeight.subtract(reward.getWeight()));
                iRewardRepository.save(unluckyReward);
            }
        }

        iRewardRepository.save(reward);
        if (reward.getIsActive()) {
            log.info("Reward status active: ID={}", id);
        }
        else {
            log.info("Reward status deactivate: ID={}", id);
        }
        return rewardMapper.toResponse(reward);
    }

    @Override
    @Transactional(readOnly = true)
    public RewardStatisticsResponse getRewardStatistics() {
        List<Reward> allRewards = iRewardRepository.findAll();

        long totalRewards = allRewards.size();
        long activeRewards = allRewards.stream().filter(Reward::getIsActive).count();
        long inactiveRewards = totalRewards - activeRewards;

        BigDecimal totalWeight = allRewards.stream()
                .map(Reward::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<String, Long> rewardsByTier = allRewards.stream()
                .collect(Collectors.groupingBy(
                        reward -> reward.getTier().getDisplayName(),
                        Collectors.summingLong(reward ->
                                reward.getQuantity() != null ? reward.getQuantity() : 999
                        )
                ));

        Map<String, Long> mostWonRewards = new HashMap<>();

        return RewardStatisticsResponse.builder()
                .totalRewards(totalRewards)
                .activeRewards(activeRewards)
                .inactiveRewards(inactiveRewards)
                .totalWeight(totalWeight)
                .rewardsByTier(rewardsByTier)
                .mostWonRewards(mostWonRewards)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getAllRemainingWeight() {
        BigDecimal currentTotalWeight = calculateTotalWeight();
        return MAX_TOTAL_WEIGHT.subtract(currentTotalWeight);
    }


    private Reward findRewardById(Long id) {
        return iRewardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy giải thưởng với ID: " + id));
    }

    private Reward findUnluckyReward() {
        for (Reward reward: iRewardRepository.findAll()) {
            if (reward.getTier().equals(RewardTier.CONSOLATION) && reward.getIsFallback()) {
                return reward;
            }
        }
        return null;

    }


    private void validateWeight(BigDecimal weight) {
        if (weight.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Tỷ lệ phải lớn hơn 0");
        }
        if (weight.compareTo(MAX_TOTAL_WEIGHT) > 0) {
            throw new IllegalArgumentException("Tỷ lệ không được vượt quá 100%");
        }
    }

    private void validateNewWeight (BigDecimal newWeight){

        BigDecimal currentTotalWeight = calculateTotalWeight();
        BigDecimal newTotalWeight = currentTotalWeight.add(newWeight);

        Reward unluckyReward = findUnluckyReward();

        if (newTotalWeight.compareTo(MAX_TOTAL_WEIGHT) > 0) {
            BigDecimal weight = newTotalWeight.subtract(MAX_TOTAL_WEIGHT);
            BigDecimal unluckyRewardWeight = null;
            if (unluckyReward != null) {
                unluckyRewardWeight = unluckyReward.getWeight();
            }
            if (unluckyReward != null) {

                unluckyReward.setWeight(unluckyRewardWeight.subtract(weight));
                if (unluckyRewardWeight.compareTo(BigDecimal.valueOf(30)) < 0) {
                    log.warn("Tỉ lệ giải thưởng không vượt quá 100%");
                    throw new IllegalArgumentException("Tỉ lệ giải thưởng không vượt quá 100%");
                }
                iRewardRepository.save(unluckyReward);
            }

        }
    }

    private BigDecimal calculateTotalWeight() {
        return iRewardRepository.findByIsActiveTrue().stream()
                .map(Reward::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private String generateSkuReward() {
        while (true) {
            String sku = "LUCK-" + UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0,8)
                    .toUpperCase();

            if (!iRewardRepository.existsBySku(sku)) {
                return sku;
            }
        }
    }

}