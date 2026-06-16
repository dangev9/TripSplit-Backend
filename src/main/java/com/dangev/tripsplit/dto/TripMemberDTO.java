package com.dangev.tripsplit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TripMemberDTO {
    private Long id;
    private Long tripId;
    private Long userId;
    private String firstName;
    private String lastName;
    private String email;
}