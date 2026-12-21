package at.anaflorea.presentation.server;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public record Route(HttpMethod method, String pattern, RouteHandler handler) {

    public Optional<Map<String, String>> match(String path) {
        String[] patternParts = pattern.split("/");
        String[] pathParts = path.split("/");

        if (patternParts.length != pathParts.length) {
            return Optional.empty();
        }

        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < patternParts.length; i++) {
            String p = patternParts[i];
            String actual = pathParts[i];

            if (p.startsWith("{") && p.endsWith("}")) {
                String name = p.substring(1, p.length() - 1);
                params.put(name, URLDecoder.decode(actual, StandardCharsets.UTF_8));
            } else if (!p.equals(actual)) {
                return Optional.empty();
            }
        }
        return Optional.of(params);
    }
}