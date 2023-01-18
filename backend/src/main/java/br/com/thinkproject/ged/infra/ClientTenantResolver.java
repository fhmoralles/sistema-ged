package br.com.thinkproject.ged.infra;

import io.quarkus.hibernate.orm.runtime.tenant.TenantResolver;
import io.vertx.ext.web.RoutingContext;
import java.util.Optional;
import javax.enterprise.context.RequestScoped;
import javax.inject.Inject;
import org.eclipse.microprofile.jwt.JsonWebToken;

@RequestScoped
public class ClientTenantResolver implements TenantResolver {

    public static final String CLIENT_INSTANCE_HEADER_KEY = "X-Client-Instance";

    @Inject
    RoutingContext context;

    @Inject
    JsonWebToken jwt;

    @Override
    public String getDefaultTenantId() {
        return "management";
    }

    @Override
    public String resolveTenantId() {
        String path = context.request().path();

        if (path.startsWith("/api/client/auth")) {
            return context.request().getHeader(CLIENT_INSTANCE_HEADER_KEY);
        }

        Optional<Object> instance = jwt.claim("instance");
        if (path.startsWith("/api/client") && instance.isPresent()) {
            return (String) instance.get();
        }

        return getDefaultTenantId();
    }

}
