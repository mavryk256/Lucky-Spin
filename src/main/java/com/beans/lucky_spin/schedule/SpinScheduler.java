package com.beans.lucky_spin.schedule;

import com.beans.lucky_spin.service.ISpinService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SpinScheduler {

    private final ISpinService spinService;

    @Scheduled(cron = "0 0 0 * * ?")
    public void resetDailyFreeSpins() {
        log.info("Starting daily free spins reset scheduler");
        try {
            spinService.resetDailyFreeSpins();
            log.info("Daily free spins reset completed successfully");
        } catch (Exception e) {
            log.error("Error during daily free spins reset", e);
        }
    }
}