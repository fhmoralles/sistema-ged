package br.com.thinkproject.ged.infra.jaxrs.exmappers;

import io.quarkus.security.UnauthorizedException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UnauthorizedExceptionMapper implements ExceptionMapper<UnauthorizedException> {

    private static final Logger LOG = LoggerFactory.getLogger(UnauthorizedExceptionMapper.class);

    @Override
    public Response toResponse(UnauthorizedException exception) {
        LOG.debug("Unauthorized", exception);

        var errorResponse = ErrorResponse.of(exception.getMessage(), ErrorCode.UNAUTHORIZED);

        return Response
            .status(Response.Status.UNAUTHORIZED)
            .entity(errorResponse)
            .type(MediaType.APPLICATION_JSON)
            .build();
    }

}
