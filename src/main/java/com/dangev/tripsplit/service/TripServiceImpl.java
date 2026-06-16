package com.dangev.tripsplit.service;

import com.dangev.tripsplit.auth.service.CustomUserDetailsService;
import com.dangev.tripsplit.dto.TripDTO;
import com.dangev.tripsplit.mapper.TripMapper;
import com.dangev.tripsplit.model.Expense;
import com.dangev.tripsplit.model.Trip;
import com.dangev.tripsplit.model.TripMember;
import com.dangev.tripsplit.model.User;
import com.dangev.tripsplit.repository.ExpenseRepository;
import com.dangev.tripsplit.repository.ExpenseSplitRepository;
import com.dangev.tripsplit.repository.TripMemberRepository;
import com.dangev.tripsplit.repository.TripRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@AllArgsConstructor
public class TripServiceImpl implements TripService {

    private final TripRepository tripRepository;
    private final TripMapper tripMapper;
    private final CustomUserDetailsService customUserDetailsService;
    private final TripMemberRepository tripMemberRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;

    @Override
    public TripDTO createTrip(TripDTO tripDto) {
        User currentUser = customUserDetailsService.getCurrentUser();

        Trip trip = tripMapper.toEntity(tripDto);
        trip.setId(null);
        trip.setCreatedAt(LocalDateTime.now());
        trip.setCreatedBy(currentUser);

        Trip savedTrip = tripRepository.save(trip);

        TripMember tripMember = TripMember.builder()
                .trip(savedTrip)
                .user(currentUser)
                .joinedAt(LocalDateTime.now())
                .build();

        tripMemberRepository.save(tripMember);

        return tripMapper.toDto(savedTrip);
    }

    @Override
    public TripDTO getTripById(Long id) {
        Trip trip = tripRepository.findById(id).orElseThrow(
                () -> new RuntimeException("Trip not found"));

        checkTripOwner(trip);

        return tripMapper.toDto(trip);    }

    @Override
    public List<TripDTO> getMyTrips() {
        User currentUser = customUserDetailsService.getCurrentUser();

        return tripRepository.findByCreatedBy(currentUser)
                .stream()
                .map(tripMapper::toDto)
                .toList();
    }

    @Override
    public TripDTO editTrip(Long id, TripDTO tripDto) {
        Trip trip = tripRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Trip not found"));

        checkTripOwner(trip);

        tripMapper.updateTripFromDto(tripDto, trip);

        Trip updatedTrip = tripRepository.save(trip);
        return tripMapper.toDto(updatedTrip);    }

    @Transactional
    @Override
    public void deleteTrip(Long tripId) {
        Trip trip = tripRepository.findById(tripId).orElseThrow(() -> new RuntimeException("Trip not found"));

        checkTripOwner(trip);

        List<Expense> expenses = expenseRepository.findByTrip(trip);

        for (Expense expense : expenses) {
            expenseSplitRepository.deleteByExpense(expense);
        }


        expenseRepository.deleteByTrip(trip);
        tripMemberRepository.deleteByTrip(trip);

        tripRepository.delete(trip);
    }

    @Override
    public void checkTripOwner(Trip trip) {
        User currentUser = customUserDetailsService.getCurrentUser();

        if (!trip.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You are not allowed to access this trip");
        }
    }
}
