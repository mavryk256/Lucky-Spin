package com.beans.lucky_spin.dto.request.user;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserFilterRequest {
    private String keyword;
    private String role;
    private Boolean isActive;
}