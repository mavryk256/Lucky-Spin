package com.beans.lucky_spin.controller;

import com.beans.lucky_spin.dto.request.PaymentRequest;
import com.beans.lucky_spin.dto.request.SpinRequest;
import com.beans.lucky_spin.dto.response.ApiResponse;
import com.beans.lucky_spin.dto.response.PaymentResponse;
import com.beans.lucky_spin.dto.response.SpinResultResponse;
import com.beans.lucky_spin.service.ISpinService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/spin")
@RequiredArgsConstructor
@Slf4j
public class SpinController {

    private final ISpinService spinService;

    @PostMapping
    public ResponseEntity<ApiResponse> performSpin(@Valid @RequestBody SpinRequest request,
                                                   Authentication authentication) {

        String email = authentication.getName();
        SpinResultResponse response = spinService.performSpin(email, request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("Quay thành công", response));
    }


    @PostMapping("/purchase")
    public ResponseEntity<ApiResponse> purchaseSpins(@Valid @RequestBody PaymentRequest request,
                                                     Authentication authentication) {

        String email = authentication.getName();
        PaymentResponse response = spinService.purchaseSpins(email, request);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("Khởi tạo thanh toán thành công", response));
    }

    /**
     * Payment callback endpoint (simulated)
     * GET /api/v1/spin/payment/callback
     */
    @GetMapping("/payment/callback")
    public ResponseEntity<ApiResponse> paymentCallback(@RequestParam String transactionId,
                                                       @RequestParam String status) {
        spinService.processPaymentCallback(transactionId, status);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ApiResponse.success("Xử lý callback thành công", null));
    }
}