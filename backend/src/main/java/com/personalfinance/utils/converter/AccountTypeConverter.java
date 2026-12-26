package com.personalfinance.utils.converter;

import com.personalfinance.model.account.AccountType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Maps {@link AccountType} values to their stable database strings. */
@Converter
public class AccountTypeConverter implements AttributeConverter<AccountType, String> {
    @Override
    public String convertToDatabaseColumn(AccountType attribute) {
        return attribute == null ? null : attribute.getValue();
    }

    @Override
    public AccountType convertToEntityAttribute(String databaseValue) {
        return databaseValue == null ? null : AccountType.fromValue(databaseValue);
    }
}
