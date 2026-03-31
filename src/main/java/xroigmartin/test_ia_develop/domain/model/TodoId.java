package xroigmartin.test_ia_develop.domain.model;

public record TodoId(Long value) {

    public TodoId {
        if (value != null && value <= 0) {
            throw new IllegalArgumentException("TodoId value must be positive");
        }
    }
}
