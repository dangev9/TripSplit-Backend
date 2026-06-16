package com.dangev.tripsplit.mapper;


import com.dangev.tripsplit.dto.TripDTO;
import com.dangev.tripsplit.model.Trip;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface TripMapper {

    TripDTO toDto(Trip trip);

    Trip toEntity(TripDTO tripDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateTripFromDto(TripDTO tripDto, @MappingTarget Trip trip);
}
