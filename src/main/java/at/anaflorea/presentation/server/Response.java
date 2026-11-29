package at.anaflorea.presentation.server;

import java.util.LinkedHashMap;
import java.util.Map;

public class Response {

    private final HttpStatus status;
    private final String body;
    private final Map<String, String> headers = new LinkedHashMap<>();

    public Response(HttpStatus status, String body) {
        this.status = status;
        this.body = body == null ? "" : body;
    }

    public static Response json(HttpStatus status, String json) {
        return new Response(status, json)
                .header("Content-Type", "application/json; charset=utf-8");
    }

    public static Response text(HttpStatus status, String text) {
        return new Response(status, text)
                .header("Content-Type", "text/plain; charset=utf-8");
    }

    public static Response empty(HttpStatus status) {
        return new Response(status, "");
    }

    public static Response error(HttpStatus status, String message) {
        String escaped = message.replace("\\", "\\\\").replace("\"", "\\\"");
        return json(status, "{\"error\":\"" + escaped + "\"}");
    }

    public Response header(String name, String value) {
        headers.put(name, value);
        return this;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public String getBody() {
        return body;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }
}