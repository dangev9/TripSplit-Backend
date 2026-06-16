package com.dangev.tripsplit.service;

import com.dangev.tripsplit.auth.service.CustomUserDetailsService;
import com.dangev.tripsplit.dto.TripMemberDTO;
import com.dangev.tripsplit.mapper.TripMemberMapper;
import com.dangev.tripsplit.model.Trip;
import com.dangev.tripsplit.model.TripMember;
import com.dangev.tripsplit.model.User;
import com.dangev.tripsplit.repository.TripMemberRepository;
import com.dangev.tripsplit.repository.TripRepository;
import com.dangev.tripsplit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TripMemberServiceImpl implements TripMemberService {

    private final TripMemberRepository tripMemberRepository;
    private final TripRepository tripRepository;
    private final UserRepository userRepository;
    private final TripService tripService;
    private final TripMemberMapper tripMemberMapper;
    private final CustomUserDetailsService customUserDetailsService;

    @Override
    public TripMemberDTO addMember(Long tripId, Long userId) {
        Trip trip = getTripOrThrow(tripId);
        tripService.checkTripOwner(trip);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (tripMemberRepository.existsByTripAndUser(trip, user)) {
            throw new RuntimeException("User is already a member of this trip");
        }

        TripMember tripMember = TripMember.builder()
                .trip(trip)
                .user(user)
                .joinedAt(LocalDateTime.now())
                .build();

        return tripMemberMapper.toDto(tripMemberRepository.save(tripMember));
    }

    @Override
    public List<TripMemberDTO> getMembers(Long tripId) {
        Trip trip = getTripOrThrow(tripId);
        checkTripAccess(trip);

        return tripMemberRepository.findByTrip(trip)
                .stream()
                .map(tripMemberMapper::toDto)
                .toList();
    }

    @Override
    public void removeMember(Long tripId, Long userId) {
        Trip trip = getTripOrThrow(tripId);
        tripService.checkTripOwner(trip);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        TripMember tripMember = tripMemberRepository.findByTripAndUser(trip, user)
                .orElseThrow(() -> new RuntimeException("Trip member not found"));

        if (trip.getCreatedBy().getId().equals(user.getId())) {
            throw new RuntimeException("Trip owner cannot be removed");
        }

        tripMemberRepository.delete(tripMember);
    }

    private Trip getTripOrThrow(Long tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new RuntimeException("Trip not found"));
    }

    private void checkTripAccess(Trip trip) {
        User currentUser = customUserDetailsService.getCurrentUser();

        if (!tripMemberRepository.existsByTripAndUser(trip, currentUser)) {
            throw new RuntimeException("You are not a member of this trip");
        }
    }
}
