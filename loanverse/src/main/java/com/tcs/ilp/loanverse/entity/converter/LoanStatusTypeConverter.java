package com.tcs.ilp.loanverse.entity.converter;

import com.tcs.ilp.loanverse.entity.enums.LoanStatusType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = false)
public class LoanStatusTypeConverter implements AttributeConverter<LoanStatusType, String> {
    @Override public String convertToDatabaseColumn(LoanStatusType attribute) {
        return attribute == null ? null : attribute.getDbValue();
    }
    @Override public LoanStatusType convertToEntityAttribute(String dbData) {
        return dbData == null ? null : LoanStatusType.fromDb(dbData);
    }
}

