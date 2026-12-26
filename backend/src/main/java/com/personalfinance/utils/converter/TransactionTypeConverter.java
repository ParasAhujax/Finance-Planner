package com.personalfinance.utils.converter;

import com.personalfinance.model.transaction.TransactionType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Maps {@link TransactionType} values to their stable database strings. */
@Converter
public class TransactionTypeConverter implements AttributeConverter<TransactionType, String> {
    @Override
    public String convertToDatabaseColumn(TransactionType attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public TransactionType convertToEntityAttribute(String databaseValue) {
        return databaseValue == null ? null : TransactionType.fromValue(databaseValue);
    }
}
