package com.dangev.tripsplit.service;

import com.dangev.tripsplit.auth.service.CustomUserDetailsService;
import com.dangev.tripsplit.dto.BalanceDTO;
import com.dangev.tripsplit.model.Expense;
import com.dangev.tripsplit.model.ExpenseSplit;
import com.dangev.tripsplit.model.Trip;
import com.dangev.tripsplit.model.User;
import com.dangev.tripsplit.repository.ExpenseRepository;
import com.dangev.tripsplit.repository.ExpenseSplitRepository;
import com.dangev.tripsplit.repository.TripMemberRepository;
import com.dangev.tripsplit.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {

    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    public List<BalanceDTO> getTripBalances(Long tripId) {
        User currentUser = customUserDetailsService.getCurrentUser();

        Trip trip = tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        if (!tripMemberRepository.existsByTripAndUser(trip, currentUser)) {
            throw new RuntimeException("You are not a member of this trip");
        }

        Map<String, BalanceDTO> balances = new LinkedHashMap<>();

        List<ExpenseSplit> splits = expenseSplitRepository.findByExpense_Trip(trip);

        for (ExpenseSplit split : splits) {
            Expense expense = split.getExpense();
            User creditor = expense.getPaidBy();
            User debtor = split.getUser();

            if (debtor.getId().equals(creditor.getId())) {
                continue;
            }

            String key = debtor.getId() + "->" + creditor.getId();

            BalanceDTO existingBalance = balances.get(key);

            if (existingBalance == null) {
                balances.put(key, BalanceDTO.builder()
                        .debtorId(debtor.getId())
                        .debtorName(debtor.getFirstName() + " " + debtor.getLastName())
                        .creditorId(creditor.getId())
                        .creditorName(creditor.getFirstName() + " " + creditor.getLastName())
                        .amount(split.getAmountOwed())
                        .build());
            } else {
                existingBalance.setAmount(existingBalance.getAmount().add(split.getAmountOwed()));
            }
        }

        return balances.values()
                .stream()
                .filter(balance -> balance.getAmount().compareTo(BigDecimal.ZERO) > 0)
                .toList();
    }
}
