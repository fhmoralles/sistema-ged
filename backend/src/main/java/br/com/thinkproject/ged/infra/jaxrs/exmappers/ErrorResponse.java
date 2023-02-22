package br.com.thinkproject.ged.infra.jaxrs.exmappers;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ErrorResponse {

    private final String message;
    private final ErrorCode code;
    private final List<FieldError> fieldErrors;

    private ErrorResponse(String message, ErrorCode code, List<FieldError> fieldErrors) {
        this.message = message;
        this.code = code;
        this.fieldErrors = fieldErrors;
    }

    public static ErrorResponse of(String message, ErrorCode code) {
        return new ErrorResponse(message, code, Collections.emptyList());
    }

    public static ErrorResponse of(String message, ErrorCode code, List<FieldError> fieldErrors) {
        return new ErrorResponse(message, code, fieldErrors);
    }

    public String getMessage() {
        return message;
    }

    public ErrorCode getCode() {
        return code;
    }

    public List<FieldError> getFieldErrors() {
        return fieldErrors;
    }

    @Override
    public String toString() {
        return "ErrorResponse{" +
            "message='" + message + '\'' +
            ", code=" + code +
            ", fieldErrors=" + fieldErrors +
            '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        ErrorResponse that = (ErrorResponse) o;

        return message.equals(that.message)
            && code == that.code
            && Objects.equals(fieldErrors, that.fieldErrors);
    }

    @Override
    public int hashCode() {
        return Objects.hash(message, code, fieldErrors);
    }

}
