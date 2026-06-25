package com.dangev.tripsplit.ai.service;

import com.dangev.tripsplit.ai.dto.AiSummaryDTO;

public interface AiSummaryService {
    AiSummaryDTO generateSummary(Long tripId);
}
