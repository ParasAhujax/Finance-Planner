package com.personalfinance.utils.converter;

import com.personalfinance.model.outbox.OutboxStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Maps {@link OutboxStatus} values to their stable database strings. */
@Converter
public class OutboxStatusConverter implements AttributeConverter<OutboxStatus, String> {
    @Override
    public String convertToDatabaseColumn(OutboxStatus attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public OutboxStatus convertToEntityAttribute(String databaseValue) {
        return databaseValue == null ? null : OutboxStatus.fromValue(databaseValue);
    }
}
