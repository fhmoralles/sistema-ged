package br.com.thinkproject.ged.infra;

import io.quarkus.runtime.StartupEvent;
import java.util.TimeZone;
import javax.enterprise.event.Observes;
import javax.inject.Singleton;

@Singleton
public class ApplicationConfiguration {

    private static final String TIMEZONE = "America/Sao_Paulo";

    public void setTimezone(@Observes StartupEvent startupEvent) {
        TimeZone.setDefault(TimeZone.getTimeZone(TIMEZONE));
        System.setProperty("user.timezone", TIMEZONE);
    }

}
