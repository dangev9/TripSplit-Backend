package com.dangev.tripsplit.service;

import com.dangev.tripsplit.dto.TripMemberDTO;

import java.util.List;

public interface TripMemberService {
    TripMemberDTO addMember(Long tripId, Long userId);

    List<TripMemberDTO> getMembers(Long tripId);

    void removeMember(Long tripId, Long userId);
}
