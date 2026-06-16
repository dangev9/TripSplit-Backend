package com.dangev.tripsplit.repository;

import com.dangev.tripsplit.model.Expense;
import com.dangev.tripsplit.model.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByTrip(Trip trip);
    void deleteByTrip(Trip trip);
}