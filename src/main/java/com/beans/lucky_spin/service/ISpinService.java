package com.beans.lucky_spin.service;

import com.beans.lucky_spin.dto.request.PaymentRequest;
import com.beans.lucky_spin.dto.request.SpinRequest;
import com.beans.lucky_spin.dto.response.PaymentResponse;
import com.beans.lucky_spin.dto.response.SpinResultResponse;

public interface ISpinService {

    SpinResultResponse performSpin(String email, SpinRequest request);

    PaymentResponse purchaseSpins(String email, PaymentRequest request);

    void processPaymentCallback(String transactionId, String status);

    void resetDailyFreeSpins();
}