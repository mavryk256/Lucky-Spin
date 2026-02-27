package com.beans.lucky_spin.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {

    private String transactionId;
    private String paymentUrl;
    private String paymentMethod;
    private BigDecimal amount;
    private int spinsPurchased;
    private String status;
    private String message;
}