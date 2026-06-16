package com.dangev.tripsplit.service;

import com.dangev.tripsplit.dto.TripDTO;
import com.dangev.tripsplit.model.Trip;

import java.util.List;

public interface TripService {

    TripDTO createTrip(TripDTO tripDto);

    TripDTO getTripById(Long id);

    List<TripDTO> getMyTrips();

    TripDTO editTrip(Long id, TripDTO tripDto);

    void deleteTrip(Long tripId);

    void checkTripOwner(Trip trip);
}
