package com.dangev.tripsplit.ai.controller;


import com.dangev.tripsplit.ai.dto.AiSummaryDTO;
import com.dangev.tripsplit.ai.service.AiSummaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trips/{tripId}/ai-summary")
@RequiredArgsConstructor
public class AiSummaryController {

    private final AiSummaryService aiSummaryService;

    @GetMapping
    public ResponseEntity<AiSummaryDTO> generateSummary(@PathVariable Long tripId) {
        return ResponseEntity.ok(aiSummaryService.generateSummary(tripId));
    }
}
