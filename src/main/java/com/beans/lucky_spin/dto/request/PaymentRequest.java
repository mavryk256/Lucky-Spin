package com.beans.lucky_spin.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentRequest {

    @Min(value = 1, message = "Số lượt quay phải từ 1")
    private int spinCount;

    @NotBlank(message = "Phương thức thanh toán không được để trống")
    private String paymentMethod; // "MOMO", "VNPAY", "ZALOPAY"

    private BigDecimal amount;
}