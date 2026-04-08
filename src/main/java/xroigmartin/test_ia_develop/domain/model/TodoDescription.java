package xroigmartin.test_ia_develop.domain.model;

public record TodoDescription(String value) {

    public TodoDescription {
        if (value != null && value.length() > 500) {
            throw new IllegalArgumentException("Description must not exceed 500 characters");
        }
    }
}
