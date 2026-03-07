package xroigmartin.test_ia_develop.application.exception;

public class BusinessPolicyViolationException extends ApplicationException {

    public BusinessPolicyViolationException(String message) {
        super("BUSINESS_POLICY_VIOLATION", message);
    }
}
