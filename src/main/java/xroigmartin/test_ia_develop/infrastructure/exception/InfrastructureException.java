package xroigmartin.test_ia_develop.infrastructure.exception;

import xroigmartin.test_ia_develop.domain.exception.BaseException;

public abstract class InfrastructureException extends BaseException {

    protected InfrastructureException(String errorCode, String message) {
        super(errorCode, message);
    }

    protected InfrastructureException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
