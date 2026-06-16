package com.dangev.tripsplit.service;

import com.dangev.tripsplit.dto.ExpenseDTO;

import java.util.List;

public interface ExpenseService {
    ExpenseDTO createExpense(Long tripId, ExpenseDTO expenseDTO);

    List<ExpenseDTO> getExpensesByTrip(Long tripId);

    ExpenseDTO getExpenseById(Long expenseId);

    ExpenseDTO editExpense(Long expenseId, ExpenseDTO expenseDTO);

    void deleteExpense(Long expenseId);
}
