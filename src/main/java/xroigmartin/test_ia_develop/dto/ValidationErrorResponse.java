package xroigmartin.test_ia_develop.dto;

import java.util.Map;

public record ValidationErrorResponse(String message, Map<String, String> errors) {}
