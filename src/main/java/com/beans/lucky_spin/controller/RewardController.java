package com.beans.lucky_spin.controller;

import com.beans.lucky_spin.dto.request.reward.AddRewardRequest;
import com.beans.lucky_spin.dto.request.reward.RewardFilterRequest;
import com.beans.lucky_spin.dto.request.reward.UpdateRewardRequest;
import com.beans.lucky_spin.dto.response.ApiResponse;
import com.beans.lucky_spin.dto.response.RewardResponse;
import com.beans.lucky_spin.dto.response.RewardStatisticsResponse;
import com.beans.lucky_spin.model.RewardTier;
import com.beans.lucky_spin.service.IRewardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/rewards")
@RequiredArgsConstructor
public class RewardController {

    private final IRewardService iRewardService;

    @GetMapping
    public ResponseEntity<ApiResponse> getAllRewards(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tier,
            @RequestParam(required = false) Boolean isActive,
            @RequestParam(required = false) BigDecimal minWeight,
            @RequestParam(required = false) BigDecimal maxWeight,
            Pageable pageable) {

        RewardFilterRequest filter = RewardFilterRequest.builder()
                .keyword(keyword)
                .tier(tier != null ? RewardTier.valueOf(tier) : null)
                .isActive(isActive != null ? isActive : true)
                .minWeight(minWeight)
                .maxWeight(maxWeight)
                .build();

        Page<RewardResponse> response = iRewardService.getAllRewards(filter, pageable);

        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách giải thưởng thành công", response));
    }


    @GetMapping("/active")
    public ResponseEntity<ApiResponse> getActiveRewards() {
        List<RewardResponse> response = iRewardService.getActiveRewards();
        return ResponseEntity.ok(ApiResponse.success("Lấy danh sách giải thưởng đang hoạt động", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getRewardById(@PathVariable Long id) {
        RewardResponse response = iRewardService.getRewardById(id);
        return ResponseEntity.ok(ApiResponse.success("Lấy thông tin giải thưởng thành công", response));
    }

    @GetMapping("/get-weight")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllRemainingWeight() {
        BigDecimal response = iRewardService.getAllRemainingWeight();
        return ResponseEntity.ok(ApiResponse.success("Lấy trọng số còn lại thành công", response));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getRewardStatistics() {
        RewardStatisticsResponse response = iRewardService.getRewardStatistics();
        return ResponseEntity.ok(ApiResponse.success("Lấy thống kê giải thưởng thành công", response));
    }


    @PostMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> addNewReward(@RequestBody @Valid AddRewardRequest request) {
        RewardResponse response = iRewardService.addNewReward(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Thêm giải thưởng mới thành công", response));
    }


    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateReward(
            @PathVariable Long id,
            @RequestBody @Valid UpdateRewardRequest request) {

        RewardResponse response = iRewardService.updateReward(id, request);
        return ResponseEntity.ok(ApiResponse.success("Cập nhật giải thưởng thành công", response));
    }


    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteReward(@PathVariable Long id) {
        iRewardService.deleteReward(id);
        return ResponseEntity.ok(ApiResponse.success("Xóa giải thưởng thành công", null));
    }


    @PutMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> activeReward(@PathVariable Long id) {
        RewardResponse response = iRewardService.activeReward(id);
        return ResponseEntity.ok(ApiResponse.success("Kích hoạt giải thưởng thành công", response));
    }
}