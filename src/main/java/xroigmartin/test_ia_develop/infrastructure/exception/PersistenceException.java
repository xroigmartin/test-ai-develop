package xroigmartin.test_ia_develop.infrastructure.exception;

public class PersistenceException extends InfrastructureException {

    public PersistenceException(String message, Throwable cause) {
        super("PERSISTENCE_ERROR", message, cause);
    }
}
