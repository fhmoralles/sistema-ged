package br.com.thinkproject.ged.infra;

import br.com.thinkproject.ged.infra.jaxrs.converters.time.JavaTimeParamConverterProvider;
import br.com.thinkproject.ged.infra.jaxrs.exmappers.ExceptionMapperFeature;
import javax.ws.rs.core.Feature;
import javax.ws.rs.core.FeatureContext;
import javax.ws.rs.ext.Provider;

@Provider
public class JaxRsConfiguration implements Feature {

    @Override
    public boolean configure(FeatureContext context) {
        context.register(new JavaTimeParamConverterProvider());
        context.register(new ExceptionMapperFeature());

        return true;
    }

}
