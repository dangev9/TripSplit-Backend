package com.dangev.tripsplit.dto;

import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BalanceDTO {

    private Long debtorId;
    private String debtorName;

    private Long creditorId;
    private String creditorName;

    private BigDecimal amount;
}