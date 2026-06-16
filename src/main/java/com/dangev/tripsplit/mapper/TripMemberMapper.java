package com.dangev.tripsplit.mapper;

import com.dangev.tripsplit.dto.TripMemberDTO;
import com.dangev.tripsplit.model.TripMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TripMemberMapper {

    @Mapping(source = "trip.id", target = "tripId")
    @Mapping(source = "user.id", target = "userId")
    @Mapping(source = "user.firstName", target = "firstName")
    @Mapping(source = "user.lastName", target = "lastName")
    @Mapping(source = "user.email", target = "email")
    TripMemberDTO toDto(TripMember tripMember);
}
