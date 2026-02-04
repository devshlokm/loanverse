//package com.tcs.ilp.loanverse.entity.converter;
//
//import com.tcs.ilp.loanverse.entity.enums.AutoType;
//import jakarta.persistence.AttributeConverter;
//import jakarta.persistence.Converter;
//
//@Converter(autoApply = true)
//public class AutoTypeConverter implements AttributeConverter<AutoType, String> {
//    @Override public String convertToDatabaseColumn(AutoType attribute) {
//        return attribute == null ? null : attribute.getDbValue();
//    }
//    @Override public AutoType convertToEntityAttribute(String dbData) {
//        return dbData == null ? null : AutoType.fromDb(dbData);
//    }
//}
//
