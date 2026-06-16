package com.dangev.tripsplit.service;

import com.dangev.tripsplit.dto.BalanceDTO;

import java.util.List;

public interface BalanceService {

    List<BalanceDTO> getTripBalances(Long tripId);
}
