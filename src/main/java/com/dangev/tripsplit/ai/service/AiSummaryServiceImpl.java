package com.dangev.tripsplit.ai.service;

import com.dangev.tripsplit.ai.dto.AiSummaryDTO;
import com.dangev.tripsplit.auth.service.CustomUserDetailsService;
import com.dangev.tripsplit.model.Expense;
import com.dangev.tripsplit.model.Trip;
import com.dangev.tripsplit.model.User;
import com.dangev.tripsplit.repository.ExpenseRepository;
import com.dangev.tripsplit.repository.TripMemberRepository;
import com.dangev.tripsplit.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;


import java.util.List;
import com.fasterxml.jackson.databind.*;


@Service
@RequiredArgsConstructor
public class AiSummaryServiceImpl implements AiSummaryService {

    private final TripRepository tripRepository;
    private final TripMemberRepository tripMemberRepository;
    private final CustomUserDetailsService customUserDetailsService;
    private final ExpenseRepository expenseRepository;
    private final ChatClient.Builder chatClientBuilder;



    @Override
    public AiSummaryDTO generateSummary(Long tripId) {
        User currentUser = customUserDetailsService.getCurrentUser();

        Trip trip = tripRepository.findById(tripId).orElseThrow(() -> new RuntimeException("Trip not found"));

        if (!tripMemberRepository.existsByTripAndUser(trip, currentUser)) {
            throw new RuntimeException("You are not a member of this trip");
        }

        List<Expense> expenses = expenseRepository.findByTrip(trip);

        String prompt = buildPrompt(trip, expenses);

        ChatClient client = chatClientBuilder.build();

        String summary = client
                .prompt()
                .user(prompt)
                .call()
                .content();


        return AiSummaryDTO.builder().summary(summary).build();
    }

    private String buildPrompt(Trip trip, List<Expense> expenses) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("Generate a short, useful travel expense summary for this trip.\n");
        prompt.append("Use a friendly but professional tone.\n");
        prompt.append("Mention total spending, biggest expenses, categories, and any useful observations.\n");
        prompt.append("Keep it under 180 words.\n\n");

        prompt.append("Trip:\n");
        prompt.append("Title: ").append(trip.getTitle()).append("\n");
        prompt.append("Description: ").append(trip.getDescription()).append("\n");
        prompt.append("Currency: ").append(trip.getCurrency()).append("\n");
        prompt.append("Dates:" ).append(trip.getStartDate()).append("-").append(trip.getEndDate()).append("\n");

        prompt.append("Expenses: \n");

        if (expenses.isEmpty()) {
            prompt.append("No expenses yet. \n");
        } else {
            for (Expense expense : expenses) {
                prompt.append("- ").append(expense.getTitle())
                        .append(" | ")
                        .append(expense.getAmount())
                        .append(" ")
                        .append(trip.getCurrency())
                        .append(" | Category: ")
                        .append(expense.getCategory())
                        .append(" | Paid by: ")
                        .append(expense.getPaidBy().getFirstName())
                        .append(" ")
                        .append(expense.getPaidBy().getLastName())
                        .append("\n");
            }
        }

        return prompt.toString();
    }
}
