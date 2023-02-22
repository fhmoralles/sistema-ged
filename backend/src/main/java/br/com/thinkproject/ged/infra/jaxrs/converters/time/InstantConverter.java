package br.com.thinkproject.ged.infra.jaxrs.converters.time;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.ext.ParamConverter;

public class InstantConverter implements ParamConverter<Instant> {

    @Override
    public Instant fromString(String value) {
        if (value == null) {
            return null;
        }

        try {
            return Instant.parse(value);
        } catch (DateTimeParseException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public String toString(Instant value) {
        return value == null ? null : value.toString();
    }

}
