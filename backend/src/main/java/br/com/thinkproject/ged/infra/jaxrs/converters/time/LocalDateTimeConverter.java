package br.com.thinkproject.ged.infra.jaxrs.converters.time;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.ext.ParamConverter;

public class LocalDateTimeConverter implements ParamConverter<LocalDateTime> {

    @Override
    public LocalDateTime fromString(String value) {
        if (value == null) {
            return null;
        }

        try {
            return LocalDateTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public String toString(LocalDateTime value) {
        return value == null ? null : value.toString();
    }

}
