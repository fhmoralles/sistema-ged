package br.com.qualyvet.ged.infra.exceptions;

public class BusinessException extends RuntimeException {

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }

    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String format, Object... args) {
        super(String.format(format, args));
    }

}
