package com.beans.lucky_spin.service;

import com.beans.lucky_spin.dto.response.LatestWinnerResponse;

import java.util.List;

public interface IDashboardService {
    List<LatestWinnerResponse> getDashboardWinners();

    void onNewWinner(Long spinHistoryId);
}
