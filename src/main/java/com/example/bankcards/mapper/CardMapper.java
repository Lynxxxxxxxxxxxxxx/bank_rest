package com.example.bankcards.mapper;

import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.entity.Card;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CardMapper {

    @Mapping(
            target = "maskedCardNumber",
            expression = "java(maskCardNumber(card.getLastFourDigits()))"
    )
    CardResponse toResponse(Card card);

    default String maskCardNumber(String lastFourDigits) {
        if (lastFourDigits == null || lastFourDigits.isEmpty()) {
            return "****";
        }
        return "**** **** **** " + lastFourDigits;
    }
}