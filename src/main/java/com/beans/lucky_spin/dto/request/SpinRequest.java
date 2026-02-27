package com.beans.lucky_spin.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpinRequest {

    @Min(value = 1, message = "Số lần quay phải từ 1")
    @Max(value = 5, message = "Tối đa chỉ quay 5 lần")
    private int spinCount = 1;
}