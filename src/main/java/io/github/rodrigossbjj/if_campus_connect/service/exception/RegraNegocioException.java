package io.github.rodrigossbjj.if_campus_connect.service.exception;

/**
 * Exceção lançada quando uma regra de negócio (RN01–RN07) é violada.
 */
public class RegraNegocioException extends RuntimeException {

    public RegraNegocioException(String message) {
        super(message);
    }
}

