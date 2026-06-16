package com.dangev.tripsplit.controller;

import com.dangev.tripsplit.dto.ExpenseDTO;
import com.dangev.tripsplit.service.ExpenseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping("/api/trips/{tripId}/expenses")
    public ResponseEntity<ExpenseDTO> createExpense(@PathVariable Long tripId, @Valid @RequestBody ExpenseDTO expenseDTO) {
        return ResponseEntity.ok(expenseService.createExpense(tripId, expenseDTO));
    }

    @GetMapping("/api/trips/{tripId}/expenses")
    public ResponseEntity<List<ExpenseDTO>> getExpensesByTrip(@PathVariable Long tripId) {
        return ResponseEntity.ok(expenseService.getExpensesByTrip(tripId));
    }

    @GetMapping("/api/expenses/{expenseId}")
    public ResponseEntity<ExpenseDTO> getExpenseById(@PathVariable Long expenseId) {
        return ResponseEntity.ok(expenseService.getExpenseById(expenseId));
    }

    @PutMapping("/api/expenses/{expenseId}")
    public ResponseEntity<ExpenseDTO> editExpense(@PathVariable Long expenseId, @RequestBody ExpenseDTO expenseDTO) {
        return ResponseEntity.ok(expenseService.editExpense(expenseId, expenseDTO));
    }

    @DeleteMapping("/api/expenses/{expenseId}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long expenseId) {
        expenseService.deleteExpense(expenseId);

        return ResponseEntity.noContent().build();
    }
}