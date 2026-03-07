package xroigmartin.test_ia_develop.application.exception;

public class UseCaseExecutionException extends ApplicationException {

    public UseCaseExecutionException(String message, Throwable cause) {
        super("USE_CASE_ERROR", message, cause);
    }
}
