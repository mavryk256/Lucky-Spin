package com.beans.lucky_spin.controller;

import com.beans.lucky_spin.dto.response.ApiResponse;
import com.beans.lucky_spin.dto.response.LatestWinnerResponse;
import com.beans.lucky_spin.service.IDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final IDashboardService iDashboardService;

    @GetMapping("user-ranking")
    public ResponseEntity<ApiResponse> getLastestWinners() {

        List<LatestWinnerResponse> responseList = iDashboardService.getDashboardWinners();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách thành công", responseList));
    }
}
