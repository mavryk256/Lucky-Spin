package com.beans.lucky_spin.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SpinHistoryResponse {
    private Long id;
    private String sku;
    private String name;
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String tier;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime spinDate;
}