package br.com.thinkproject.ged.infra.jaxrs.exmappers;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import javax.validation.Path;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ConstraintViolationExceptionMapper implements ExceptionMapper<ConstraintViolationException> {

    private static final Logger LOG = LoggerFactory.getLogger(ConstraintViolationExceptionMapper.class);

    @Override
    public Response toResponse(ConstraintViolationException exception) {

        LOG.debug("Constraint violation", exception);

        List<FieldError> fieldErrors = violationsToFieldErrors(exception.getConstraintViolations());
        FieldError firstError = fieldErrors.get(0);

        var errorResponse = ErrorResponse.of(
            firstError.getMessage(),
            ErrorCode.CLIENT_ERROR,
            fieldErrors
        );

        return Response
            .status(Response.Status.BAD_REQUEST)
            .entity(errorResponse)
            .type(MediaType.APPLICATION_JSON)
            .build();
    }

    public List<FieldError> violationsToFieldErrors(Set<ConstraintViolation<?>> violations) {
        return violations.stream()
            .map(violation -> {
                String field = Optional
                    .ofNullable(violation.getPropertyPath())
                    .map(this::lastElement)
                    .map(Path.Node::getName)
                    .orElse(null);

                return FieldError.of(field, violation.getMessage());
            })
            .collect(Collectors.toList());
    }

    private Path.Node lastElement(Path path) {
        List<Path.Node> nodes = iterableToList(path);
        return nodes.get(nodes.size() - 1);
    }

    private List<Path.Node> iterableToList(Path path) {
        ArrayList<Path.Node> nodes = new ArrayList<>();
        path.forEach(nodes::add);
        return nodes;
    }

}
