package com.beans.lucky_spin.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRankingResponse {
    private String username;
    private String email;
    private int rank;

}
