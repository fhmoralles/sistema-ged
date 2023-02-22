package br.com.thinkproject.ged.infra.jaxrs.exmappers;

import br.com.thinkproject.ged.infra.exceptions.BusinessException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BusinessExceptionMapper implements ExceptionMapper<BusinessException> {

    private static final Logger LOG = LoggerFactory.getLogger(BusinessExceptionMapper.class);

    @Override
    public Response toResponse(BusinessException exception) {
        LOG.debug("Business exception", exception);

        ErrorResponse errorResponse = ErrorResponse.of(exception.getMessage(), ErrorCode.CLIENT_ERROR);

        return Response
            .status(Response.Status.BAD_REQUEST)
            .entity(errorResponse)
            .type(MediaType.APPLICATION_JSON)
            .build();
    }

}
