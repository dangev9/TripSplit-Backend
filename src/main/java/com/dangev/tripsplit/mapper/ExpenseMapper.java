package com.dangev.tripsplit.mapper;

import com.dangev.tripsplit.dto.ExpenseDTO;
import com.dangev.tripsplit.model.Expense;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ExpenseMapper {
    @Mapping(source = "trip.id", target = "tripId")
    @Mapping(source = "paidBy.id", target = "paidByUserId")
    ExpenseDTO toDto(Expense expense);

    @Mapping(target = "trip", ignore = true)
    @Mapping(target = "paidBy", ignore = true)
    Expense toEntity(ExpenseDTO expenseDTO);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "trip", ignore = true)
    @Mapping(target = "paidBy", ignore = true)
    void updateExpenseFromDto(
            ExpenseDTO expenseDTO,
            @MappingTarget Expense expense
    );
}
