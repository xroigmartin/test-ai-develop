package xroigmartin.test_ia_develop.domain.model;

public record TodoTitle(String value) {

    public TodoTitle {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Title must not be blank");
        }
        if (value.length() > 100) {
            throw new IllegalArgumentException("Title must not exceed 100 characters");
        }
    }
}
