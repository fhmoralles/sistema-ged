package br.com.thinkproject.ged.infra.jaxrs.converters.time;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import javax.ws.rs.ext.ParamConverter;
import javax.ws.rs.ext.ParamConverterProvider;

public class JavaTimeParamConverterProvider implements ParamConverterProvider {

    @SuppressWarnings("unchecked")
    @Override
    public <T> ParamConverter<T> getConverter(Class<T> rawType, Type type, Annotation[] annotations) {
        if (LocalDateTime.class.equals(rawType)) {
            return (ParamConverter<T>) new LocalDateTimeConverter();
        }

        if (LocalDate.class.equals(rawType)) {
            return (ParamConverter<T>) new LocalDateConverter();
        }

        if (YearMonth.class.equals(rawType)) {
            return (ParamConverter<T>) new YearMonthConverter();
        }

        if (Instant.class.equals(rawType)) {
            return (ParamConverter<T>) new InstantConverter();
        }

        return null;
    }

}
