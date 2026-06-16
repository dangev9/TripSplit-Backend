package com.dangev.tripsplit.service;

import com.dangev.tripsplit.auth.service.CustomUserDetailsService;
import com.dangev.tripsplit.dto.ExpenseDTO;
import com.dangev.tripsplit.mapper.ExpenseMapper;
import com.dangev.tripsplit.model.Expense;
import com.dangev.tripsplit.model.ExpenseSplit;
import com.dangev.tripsplit.model.Trip;
import com.dangev.tripsplit.model.User;
import com.dangev.tripsplit.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final UserRepository userRepository;
    private final ExpenseMapper expenseMapper;
    private final CustomUserDetailsService customUserDetailsService;
    private final ExpenseSplitRepository expenseSplitRepository;

    @Override
    public ExpenseDTO createExpense(Long tripId, ExpenseDTO expenseDTO) {
        User currentUser = customUserDetailsService.getCurrentUser();

        Trip trip = getTripOrThrow(tripId);

        checkTripAccess(trip, currentUser);

        User paidBy = userRepository.findById(expenseDTO.getPaidByUserId())
                .orElseThrow(() -> new RuntimeException("Paid by user not found"));

        checkTripAccess(trip, paidBy);

        Expense expense = expenseMapper.toEntity(expenseDTO);
        expense.setId(null);
        expense.setTrip(trip);
        expense.setPaidBy(paidBy);
        expense.setCreatedAt(LocalDateTime.now());

        Expense savedExpense = expenseRepository.save(expense);

        createEqualSplits(savedExpense, expenseDTO.getParticipantIds());

        return expenseMapper.toDto(savedExpense);
    }

    @Override
    public List<ExpenseDTO> getExpensesByTrip(Long tripId) {
        User currentUser = customUserDetailsService.getCurrentUser();

        Trip trip = getTripOrThrow(tripId);

        checkTripAccess(trip, currentUser);

        return expenseRepository.findByTrip(trip)
                .stream()
                .map(expenseMapper::toDto)
                .toList();    }

    @Override
    public ExpenseDTO getExpenseById(Long expenseId) {
        User currentUser = customUserDetailsService.getCurrentUser();

        Expense expense = getExpenseOrThrow(expenseId);

        checkTripAccess(expense.getTrip(), currentUser);

        return expenseMapper.toDto(expense);
    }

    @Override
    public ExpenseDTO editExpense(Long expenseId, ExpenseDTO expenseDTO) {
        User currentUser = customUserDetailsService.getCurrentUser();

        Expense expense = getExpenseOrThrow(expenseId);

        checkTripAccess(expense.getTrip(), currentUser);

        expenseMapper.updateExpenseFromDto(expenseDTO, expense);

        if (expenseDTO.getPaidByUserId() != null) {
            User paidBy = userRepository.findById(expenseDTO.getPaidByUserId())
                    .orElseThrow(() -> new RuntimeException("Paid by user not found"));

            checkTripAccess(expense.getTrip(), paidBy);

            expense.setPaidBy(paidBy);
        }

        Expense updatedExpense = expenseRepository.save(expense);

        if (expenseDTO.getParticipantIds() != null && !expenseDTO.getParticipantIds().isEmpty()) {
            expenseSplitRepository.deleteByExpense(updatedExpense);
            createEqualSplits(updatedExpense, expenseDTO.getParticipantIds());
        }

        return expenseMapper.toDto(updatedExpense);
    }

    @Override
    public void deleteExpense(Long expenseId) {
        User currentUser = customUserDetailsService.getCurrentUser();

        Expense expense = getExpenseOrThrow(expenseId);

        checkTripAccess(expense.getTrip(), currentUser);

        expenseSplitRepository.deleteByExpense(expense);
        expenseRepository.delete(expense);
    }

    private Trip getTripOrThrow(Long tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));
    }

    private Expense getExpenseOrThrow(Long expenseId) {
        return expenseRepository.findById(expenseId)
                .orElseThrow(() -> new RuntimeException("Expense not found"));
    }

    private void checkTripAccess(Trip trip, User user) {
        if (!tripMemberRepository.existsByTripAndUser(trip, user)) {
            throw new RuntimeException("User is not a member of this trip");
        }
    }

    private void createEqualSplits(Expense expense, List<Long> participantIds) {
        if (participantIds == null || participantIds.isEmpty()) {
            throw new RuntimeException("Expense must have at least one participant");
        }

        BigDecimal amountPerPerson = expense.getAmount()
                .divide(BigDecimal.valueOf(participantIds.size()), 2, RoundingMode.HALF_UP);

        for (Long userId : participantIds) {
            User participant = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Participant not found"));

            checkTripAccess(expense.getTrip(), participant);

            ExpenseSplit split = ExpenseSplit.builder()
                    .expense(expense)
                    .user(participant)
                    .amountOwed(amountPerPerson)
                    .build();

            expenseSplitRepository.save(split);
        }
    }
}
