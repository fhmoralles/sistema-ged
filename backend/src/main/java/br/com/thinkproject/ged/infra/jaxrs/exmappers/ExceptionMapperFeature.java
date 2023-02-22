package br.com.thinkproject.ged.infra.jaxrs.exmappers;

import javax.ws.rs.core.Feature;
import javax.ws.rs.core.FeatureContext;

public class ExceptionMapperFeature implements Feature {

    @Override
    public boolean configure(FeatureContext context) {
        context.register(ConstraintViolationExceptionMapper.class);
        context.register(RuntimeExceptionMapper.class);
        context.register(UnauthorizedExceptionMapper.class);
        context.register(WebApplicationExceptionMapper.class);
        context.register(BusinessExceptionMapper.class);

        return true;
    }

}
