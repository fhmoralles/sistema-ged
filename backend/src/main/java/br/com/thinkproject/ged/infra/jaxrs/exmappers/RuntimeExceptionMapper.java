package br.com.thinkproject.ged.infra.jaxrs.exmappers;

import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RuntimeExceptionMapper implements ExceptionMapper<RuntimeException> {

    private static final Logger LOG = LoggerFactory.getLogger(RuntimeExceptionMapper.class);

    private static final String MS_UNEXPECTED_ERROR = "Não foi possível realizar a operação!";

    @Override
    public Response toResponse(RuntimeException exception) {

        String cause = checkCause(exception.getCause());
        LOG.error(cause, exception);
        var errorResponse = ErrorResponse.of(cause, ErrorCode.SERVER_ERROR);

        return Response
            .serverError()
            .entity(errorResponse)
            .type(MediaType.APPLICATION_JSON)
            .build();
    }

    public static String checkCause(Throwable throwable) {

        if (throwable == null) {
            return MS_UNEXPECTED_ERROR;
        }

        if (throwable instanceof javax.validation.ConstraintViolationException) {
            return ((javax.validation.ConstraintViolationException)throwable)
                    .getConstraintViolations().iterator().next().getMessage();
        }

        if (throwable.getCause() == null) {
            //for (Map.Entry<String, String> pair : fkConstraints.entrySet()) {
            for (EnumFkMapper fkMapper: EnumFkMapper.values()) {
                if (throwable.getMessage().contains(fkMapper.getKey())) {
                    return fkMapper.getValue();
                }
            }
        }

        return checkCause(throwable.getCause());
    }
}



