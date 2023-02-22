package br.com.thinkproject.ged.infra.jaxrs.exmappers;

import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WebApplicationExceptionMapper implements ExceptionMapper<WebApplicationException> {

    private static final Logger LOG = LoggerFactory.getLogger(WebApplicationExceptionMapper.class);

    @Override
    public Response toResponse(WebApplicationException exception) {
        LOG.debug("WebApplicationException.", exception);

        var response = exception.getResponse();

        var errorResponse = ErrorResponse.of(
            exception.getMessage(),
            responseStatusToErrorCode(response.getStatusInfo())
        );

        return Response.fromResponse(response)
            .entity(errorResponse)
            .type(MediaType.APPLICATION_JSON)
            .build();
    }

    private ErrorCode responseStatusToErrorCode(Response.StatusType statusInfo) {
        if (statusInfo.toEnum() == Response.Status.UNAUTHORIZED) {
            return ErrorCode.UNAUTHORIZED;
        }

        if (statusInfo.toEnum() == Response.Status.FORBIDDEN) {
            return ErrorCode.FORBIDDEN;
        }

        if (statusInfo.getFamily() == Response.Status.Family.CLIENT_ERROR) {
            return ErrorCode.CLIENT_ERROR;
        }

        return ErrorCode.SERVER_ERROR;
    }

}
