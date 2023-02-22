package br.com.thinkproject.ged.infra.persistence.converters;

import javax.persistence.AttributeConverter;
import javax.persistence.Converter;

/**
 * JPA Converter that removes any leading and trailing spaces from a string.
 */
@Converter
public class StringTrimConverter implements AttributeConverter<String, String> {

    @Override
    public String convertToDatabaseColumn(String attribute) {
        if (attribute == null) {
            return null;
        }

        return attribute.trim();
    }

    @Override
    public String convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }

        return dbData.trim();
    }

}
