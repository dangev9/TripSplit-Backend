package com.dangev.tripsplit.controller;

import com.dangev.tripsplit.dto.BalanceDTO;
import com.dangev.tripsplit.service.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips/{tripId}/balances")
@RequiredArgsConstructor
public class BalanceController {

    private final BalanceService balanceService;

    @GetMapping
    public ResponseEntity<List<BalanceDTO>> getTripBalances(@PathVariable Long tripId) {
        return ResponseEntity.ok(balanceService.getTripBalances(tripId));
    }
}
