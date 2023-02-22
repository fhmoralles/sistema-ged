package br.com.thinkproject.ged.infra.jaxrs.converters.time;

import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.ext.ParamConverter;

public class YearMonthConverter implements ParamConverter<YearMonth> {

    @Override
    public YearMonth fromString(String value) {
        if (value == null) {
            return null;
        }

        try {
            return YearMonth.parse(value);
        } catch (DateTimeParseException e) {
            throw new BadRequestException(e);
        }
    }

    @Override
    public String toString(YearMonth value) {
        return value == null ? null : value.toString();
    }

}
