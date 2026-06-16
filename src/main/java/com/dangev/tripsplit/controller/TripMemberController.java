package com.dangev.tripsplit.controller;

import com.dangev.tripsplit.dto.TripMemberDTO;
import com.dangev.tripsplit.service.TripMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips/{tripId}/members")
@RequiredArgsConstructor
public class TripMemberController {

    private final TripMemberService tripMemberService;

    @PostMapping("/{userId}")
    public ResponseEntity<TripMemberDTO> addMember(@PathVariable Long tripId, @PathVariable Long userId) {
        return ResponseEntity.ok(tripMemberService.addMember(tripId, userId));
    }

    @GetMapping
    public ResponseEntity<List<TripMemberDTO>> getMembers(@PathVariable Long tripId) {
        return ResponseEntity.ok(tripMemberService.getMembers(tripId));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeMember(@PathVariable Long tripId, @PathVariable Long userId) {
        tripMemberService.removeMember(tripId, userId);

        return ResponseEntity.noContent().build();
    }
}
