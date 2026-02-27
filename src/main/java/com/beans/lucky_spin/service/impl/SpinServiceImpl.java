package com.beans.lucky_spin.service.impl;

import com.beans.lucky_spin.common.RankingConstants;
import com.beans.lucky_spin.dto.request.PaymentRequest;
import com.beans.lucky_spin.dto.request.SpinRequest;
import com.beans.lucky_spin.dto.response.PaymentResponse;
import com.beans.lucky_spin.dto.response.SpinResultResponse;
import com.beans.lucky_spin.exception.InsufficientSpinsException;
import com.beans.lucky_spin.exception.ResourceNotFoundException;
import com.beans.lucky_spin.mapper.RewardMapper;
import com.beans.lucky_spin.model.*;
import com.beans.lucky_spin.repository.IRewardRepository;
import com.beans.lucky_spin.repository.ISpinHistoryRepository;
import com.beans.lucky_spin.repository.IUserRepository;
import com.beans.lucky_spin.service.IBaseRedisService;
import com.beans.lucky_spin.service.IDashboardService;
import com.beans.lucky_spin.service.ISpinService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class SpinServiceImpl implements ISpinService {

    private static final int DAILY_FREE_SPINS = 5;
    private static final BigDecimal PRICE_PER_SPIN = new BigDecimal("10000");

    private final IUserRepository userRepository;
    private final IRewardRepository rewardRepository;
    private final ISpinHistoryRepository spinHistoryRepository;
    private final IBaseRedisService redisService;
    private final IDashboardService dashboardService;
    private final RewardMapper rewardMapper;



    @Override
    @Transactional
    public SpinResultResponse performSpin(String email, SpinRequest request) {
        User user = findUserByEmailWithLock(email);
        int spinCount = request.getSpinCount();

        checkAndResetDailyFreeSpins(user);
        validateAndDeductSpins(user, spinCount);

        List<Reward> wonRewards = new ArrayList<>();
        List<Long> savedHistoryIds = new ArrayList<>();

        for (int i = 0; i < spinCount; i++) {
            Reward reward = selectRandomReward();
            wonRewards.add(reward);

            SpinType spinType = determineSpinType(user, i, spinCount);
            SpinHistory saved = saveSpinHistory(user, reward, spinType);
            savedHistoryIds.add(saved.getId());

            reward.decrementQuantity();
        }

        updateRankingInRedis(user.getId(), spinCount);

        userRepository.save(user);
        rewardRepository.saveAll(wonRewards);

        savedHistoryIds.forEach(dashboardService::onNewWinner);

        return SpinResultResponse.builder()
                .rewards(rewardMapper.toResponseList(wonRewards))
                .remainingFreeSpins(user.getFreeSpins())
                .remainingPaidSpins(user.getPaidSpins())
                .totalSpinsUsed(spinCount)
                .spinTime(LocalDateTime.now())
                .build();
    }

    @Override
    @Transactional
    public PaymentResponse purchaseSpins(String email, PaymentRequest request) {
        User user = findUserByEmail(email);

        BigDecimal totalAmount = PRICE_PER_SPIN.multiply(BigDecimal.valueOf(request.getSpinCount()));
        request.setAmount(totalAmount);

        String transactionId = UUID.randomUUID().toString();
        String paymentUrl = generateMockPaymentUrl(transactionId, request);

        log.info("Payment initiated for user: {}, amount: {}, spins: {}",
                email, totalAmount, request.getSpinCount());

        user.addPaidSpins(request.getSpinCount());
        userRepository.save(user);

        return PaymentResponse.builder()
                .transactionId(transactionId)
                .paymentUrl(paymentUrl)
                .paymentMethod(request.getPaymentMethod())
                .amount(totalAmount)
                .spinsPurchased(request.getSpinCount())
                .status("SUCCESS")
                .message("Thanh toán thành công. Đã thêm " + request.getSpinCount() + " lượt quay.")
                .build();
    }

    @Override
    @Transactional
    public void processPaymentCallback(String transactionId, String status) {
        log.info("Processing payment callback - Transaction: {}, Status: {}", transactionId, status);
        if ("SUCCESS".equalsIgnoreCase(status)) {
            log.info("Payment successful for transaction: {}", transactionId);
        } else {
            log.warn("Payment failed for transaction: {}", transactionId);
        }
    }

    @Override
    @Transactional
    public void resetDailyFreeSpins() {
        List<User> allUsers = userRepository.findAll();
        LocalDate today = LocalDate.now();

        List<User> usersToReset = allUsers.stream()
                .filter(u -> u.getLastFreeSpinDate() == null || !u.getLastFreeSpinDate().equals(today))
                .toList();

        usersToReset.forEach(user -> {
            user.addFreeSpins(DAILY_FREE_SPINS);
            user.setLastFreeSpinDate(today);
        });

        userRepository.saveAll(usersToReset);
        log.info("Daily free spins reset completed for {} users", usersToReset.size());
    }


    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy người dùng với email: " + email));
    }


    private User findUserByEmailWithLock(String email) {
        return userRepository.findByEmailWithLock(email)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy người dùng với email: " + email));
    }

    private void checkAndResetDailyFreeSpins(User user) {
        LocalDate today = LocalDate.now();
        if (user.getLastFreeSpinDate() == null || !user.getLastFreeSpinDate().equals(today)) {
            user.addFreeSpins(DAILY_FREE_SPINS);
            user.setLastFreeSpinDate(today);
            log.info("Added {} daily free spins to user: {}", DAILY_FREE_SPINS, user.getEmail());
        }
    }

    private void validateAndDeductSpins(User user, int spinCount) {
        if (user.getTotalSpins() < spinCount) {
            throw new InsufficientSpinsException(
                    String.format("Không đủ lượt quay. Cần: %d, Có: %d", spinCount, user.getTotalSpins()));
        }

        int freeSpinsToUse = Math.min(spinCount, user.getFreeSpins());
        int paidSpinsToUse = spinCount - freeSpinsToUse;

        if (freeSpinsToUse > 0) user.decrementFreeSpins(freeSpinsToUse);
        if (paidSpinsToUse > 0) user.decrementPaidSpins(paidSpinsToUse);

        log.info("User {} used {} free spins and {} paid spins",
                user.getEmail(), freeSpinsToUse, paidSpinsToUse);
    }

    private SpinType determineSpinType(User user, int currentIndex, int totalSpins) {
        int freeSpinsToUse = Math.min(totalSpins, user.getFreeSpins());
        return currentIndex < freeSpinsToUse ? SpinType.FREE : SpinType.PAID;
    }

    private Reward selectRandomReward() {
        List<Reward> available = rewardRepository.findByIsActiveTrue().stream()
                .filter(Reward::isAvailable)
                .sorted(Comparator.comparing(Reward::getId))
                .toList();

        if (available.isEmpty()) {
            throw new ResourceNotFoundException("Không có giải thưởng khả dụng");
        }

        BigDecimal totalWeight = available.stream()
                .map(Reward::getWeight)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal random = BigDecimal.valueOf(Math.random()).multiply(totalWeight);
        BigDecimal cumulative = BigDecimal.ZERO;

        for (Reward reward : available) {
            cumulative = cumulative.add(reward.getWeight());
            if (random.compareTo(cumulative) <= 0) {
                log.info("Selected reward: {} ({})", reward.getName(), reward.getTier().getDisplayName());
                return reward;
            }
        }

        return available.get(available.size() - 1);
    }

    private SpinHistory saveSpinHistory(User user, Reward reward, SpinType spinType) {
        SpinHistory spinHistory = SpinHistory.builder()
                .user(user)
                .reward(reward)
                .spinType(spinType)
                .spinDate(LocalDateTime.now())
                .build();

        user.addSpinHistory(spinHistory);
        return spinHistoryRepository.save(spinHistory);
    }


    private void updateRankingInRedis(Long userId, int spinCount) {
        try {
            redisService.sortedSetIncrementScore(
                    RankingConstants.RANKING_KEY,
                    String.valueOf(userId),
                    spinCount
            );
            log.debug("Updated ranking for userId={}, +{} spins", userId, spinCount);
        } catch (Exception e) {
            log.error("Failed to update ranking for userId={}: {}", userId, e.getMessage());
        }
    }

    private String generateMockPaymentUrl(String transactionId, PaymentRequest request) {
        String baseUrl = switch (request.getPaymentMethod().toUpperCase()) {
            case "MOMO"    -> "https://payment.momo.vn/pay?";
            case "VNPAY"   -> "https://payment.vnpay.vn/pay?";
            case "ZALOPAY" -> "https://payment.zalopay.vn/pay?";
            default        -> "https://payment.example.com/pay?";
        };

        return String.format("%stransactionId=%s&amount=%s&returnUrl=%s",
                baseUrl, transactionId, request.getAmount(),
                "http://localhost:8080/api/v1/payment/callback");
    }
}