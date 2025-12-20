package app.util;

import java.util.HashMap;
import java.util.Map;

public final class ErrorResponse {
    private ErrorResponse() { }

    public static Map<String, String> notFound(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return error;
    }

    public static Map<String, String> badRequest(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "invalid request");
        error.put("details", message);
        return error;
    }

    public static Map<String, String> serverError(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "internal error");
        error.put("details", message);
        return error;
    }
}
