package com.beans.lucky_spin.service.impl;

import com.beans.lucky_spin.common.DashboardConstants;
import com.beans.lucky_spin.dto.response.LatestWinnerResponse;
import com.beans.lucky_spin.dto.response.WinnerNotification;
import com.beans.lucky_spin.model.RewardTier;
import com.beans.lucky_spin.model.SpinHistory;
import com.beans.lucky_spin.repository.ISpinHistoryRepository;
import com.beans.lucky_spin.service.IBaseRedisService;
import com.beans.lucky_spin.service.IDashboardService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class DashboardServiceImpl implements IDashboardService {

    private final ISpinHistoryRepository spinHistoryRepository;
    private final IBaseRedisService redisService;
    private final SimpMessagingTemplate messagingTemplate;

    private static final String WINNER_TOPIC = "/topic/winners";

    private static final List<RewardTier> DISPLAY_TIERS = List.of(
            RewardTier.SPECIAL,
            RewardTier.FIRST_PRIZE,
            RewardTier.SECOND_PRIZE,
            RewardTier.THIRD_PRIZE,
            RewardTier.ENCOURAGEMENT
    );

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule());


    @Override
    public List<LatestWinnerResponse> getDashboardWinners() {
        List<LatestWinnerResponse> cached = getFromCache();
        if (cached != null) {
            log.debug("Dashboard winners served from cache ({} entries)", cached.size());
            return cached;
        }

        log.info("Cache miss – rebuilding dashboard winners from DB");
        List<LatestWinnerResponse> winners = buildWinnersFromDb();
        saveToCache(winners);
        return winners;
    }

    @Override
    public void onNewWinner(Long spinHistoryId) {
        spinHistoryRepository.findByIdWithDetails(spinHistoryId).ifPresentOrElse(
                spinHistory -> {
                    if (!isDisplayedTier(spinHistory.getRewardTier())) {
                        log.debug("Tier {} not on dashboard, skip", spinHistory.getRewardTier());
                        return;
                    }
                    updateCache(spinHistory);
                    broadcastToClients(spinHistory);
                },
                () -> log.warn("SpinHistory id={} not found, skip", spinHistoryId)
        );
    }


    private void broadcastToClients(SpinHistory spinHistory) {
        try {
            WinnerNotification notification = WinnerNotification.builder()
                    .username(spinHistory.getUserUsername())
                    .rewardName(spinHistory.getRewardName())
                    .rewardTier(spinHistory.getRewardTier())
                    .rewardTierDisplay(
                            spinHistory.getRewardTier() != null
                                    ? spinHistory.getRewardTier().getDisplayName()
                                    : null
                    )
                    .wonAt(spinHistory.getSpinDate())
                    .build();

            messagingTemplate.convertAndSend(WINNER_TOPIC, notification);

            log.info("Broadcast winner popup → user={}, reward={}, tier={}",
                    notification.getUsername(),
                    notification.getRewardName(),
                    notification.getRewardTierDisplay());

        } catch (Exception e) {
            log.error("Failed to broadcast winner notification: {}", e.getMessage());
        }
    }

    private List<LatestWinnerResponse> getFromCache() {
        try {
            Object raw = redisService.get(DashboardConstants.WINNERS_CACHE_KEY);
            if (raw == null) return null;
            return OBJECT_MAPPER.convertValue(raw, new TypeReference<>() {});
        } catch (Exception e) {
            log.warn("Failed to read dashboard cache, will rebuild: {}", e.getMessage());
            return null;
        }
    }

    private void saveToCache(List<LatestWinnerResponse> winners) {
        try {
            redisService.set(
                    DashboardConstants.WINNERS_CACHE_KEY,
                    winners,
                    DashboardConstants.CACHE_TTL_SECONDS
            );
        } catch (Exception e) {
            log.error("Failed to save dashboard cache: {}", e.getMessage());
        }
    }

    private void updateCache(SpinHistory spinHistory) {
        List<LatestWinnerResponse> current = getFromCache();
        if (current == null) current = buildWinnersFromDb();

        List<LatestWinnerResponse> updated = new ArrayList<>();
        updated.add(toResponse(spinHistory));
        updated.addAll(current);

        if (updated.size() > DashboardConstants.MAX_WINNERS) {
            updated = updated.subList(0, DashboardConstants.MAX_WINNERS);
        }

        updated = sortByTierThenTime(updated);

        saveToCache(updated);
    }

    private List<LatestWinnerResponse> buildWinnersFromDb() {
        PageRequest page = PageRequest.of(0, DashboardConstants.LIMIT_PER_TIER);

        List<LatestWinnerResponse> allWinners = DISPLAY_TIERS.stream()
                .flatMap(tier -> spinHistoryRepository.findLatestByRewardTier(tier, page).stream())
                .map(this::toResponse)
                .toList();

        return sortByTierThenTime(allWinners).stream()
                .limit(DashboardConstants.MAX_WINNERS)
                .toList();
    }

    private List<LatestWinnerResponse> sortByTierThenTime(List<LatestWinnerResponse> winners) {
        return winners.stream()
                .sorted(Comparator
                        .comparingInt((LatestWinnerResponse w) -> getTierOrder(w.getRewardTier()))
                        .thenComparing(LatestWinnerResponse::getWonAt, Comparator.reverseOrder())
                )
                .toList();
    }

    private int getTierOrder(RewardTier tier) {
        if (tier == null) return 999;
        int index = DISPLAY_TIERS.indexOf(tier);
        return index >= 0 ? index : 999;
    }

    private LatestWinnerResponse toResponse(SpinHistory spinHistory) {
        return LatestWinnerResponse.builder()
                .userId(spinHistory.getUserId())
                .username(spinHistory.getUserUsername())
                .rewardName(spinHistory.getRewardName())
                .rewardSku(spinHistory.getRewardSku())
                .rewardTier(spinHistory.getRewardTier())
                .rewardTierDisplay(
                        spinHistory.getRewardTier() != null
                                ? spinHistory.getRewardTier().getDisplayName()
                                : null
                )
                .wonAt(spinHistory.getSpinDate())
                .build();
    }

    private boolean isDisplayedTier(RewardTier tier) {
        return tier != null && DISPLAY_TIERS.contains(tier);
    }
}