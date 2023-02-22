package br.com.thinkproject.ged.infra.jaxrs.converters.time;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.ext.ParamConverter;

public class LocalDateConverter implements ParamConverter<LocalDate> {

    @Override
    public LocalDate fromString(String value) {
        if (value == null) {
            return null;
        }

        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public String toString(LocalDate value) {
        return value == null ? null : value.toString();
    }

}
