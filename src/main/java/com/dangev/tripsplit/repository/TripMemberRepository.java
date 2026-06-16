package com.dangev.tripsplit.repository;

import com.dangev.tripsplit.model.Trip;
import com.dangev.tripsplit.model.TripMember;
import com.dangev.tripsplit.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TripMemberRepository extends JpaRepository<TripMember, Long> {

    List<TripMember> findByTrip(Trip trip);

    List<TripMember> findByUser(User user);

    Optional<TripMember> findByTripAndUser(Trip trip, User user);

    boolean existsByTripAndUser(Trip trip, User user);

    void deleteByTrip(Trip trip);
}