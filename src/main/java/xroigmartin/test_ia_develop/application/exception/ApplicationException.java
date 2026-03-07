package xroigmartin.test_ia_develop.application.exception;

import xroigmartin.test_ia_develop.domain.exception.BaseException;

public abstract class ApplicationException extends BaseException {

    protected ApplicationException(String errorCode, String message) {
        super(errorCode, message);
    }

    protected ApplicationException(String errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
