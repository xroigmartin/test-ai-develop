package xroigmartin.test_ia_develop.domain.exception;

public abstract class DomainException extends BaseException {

    protected DomainException(String errorCode, String message) {
        super(errorCode, message);
    }
}
