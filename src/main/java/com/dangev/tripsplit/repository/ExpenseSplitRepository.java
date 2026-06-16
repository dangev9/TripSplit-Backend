package com.dangev.tripsplit.repository;

import com.dangev.tripsplit.model.Expense;
import com.dangev.tripsplit.model.ExpenseSplit;
import com.dangev.tripsplit.model.Trip;
import com.dangev.tripsplit.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {

    List<ExpenseSplit> findByExpense(Expense expense);

    List<ExpenseSplit> findByExpense_Trip(Trip trip);

    List<ExpenseSplit> findByUser(User user);

    void deleteByExpense(Expense expense);
}