package at.anaflorea.presentation.server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class Router implements HttpHandler {

    private final List<Route> routes = new ArrayList<>();

    public void add(HttpMethod method, String pattern, RouteHandler handler) {
        routes.add(new Route(method, pattern, handler));
    }

    public void get(String pattern, RouteHandler handler) {
        add(HttpMethod.GET, pattern, handler);
    }

    public void post(String pattern, RouteHandler handler) {
        add(HttpMethod.POST, pattern, handler);
    }

    public void put(String pattern, RouteHandler handler) {
        add(HttpMethod.PUT, pattern, handler);
    }

    public void delete(String pattern, RouteHandler handler) {
        add(HttpMethod.DELETE, pattern, handler);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Response response;
        try {
            response = dispatch(exchange);
        } catch (Exception e) {
            e.printStackTrace();
            response = Response.error(HttpStatus.INTERNAL_SERVER_ERROR, "Interner Serverfehler");
        }
        send(exchange, response);
    }

    private Response dispatch(HttpExchange exchange) throws Exception {
        HttpMethod method = HttpMethod.from(exchange.getRequestMethod());
        String path = exchange.getRequestURI().getPath();

        Set<String> allowedMethods = new LinkedHashSet<>();

        for (Route route : routes) {
            Optional<Map<String, String>> match = route.match(path);
            if (match.isEmpty()) {
                continue;
            }
            if (route.method() == method) {
                Request request = RequestParser.parse(exchange, match.get());
                return route.handler().handle(request);
            }
            allowedMethods.add(route.method().name());
        }

        if (!allowedMethods.isEmpty()) {
            return Response.error(HttpStatus.METHOD_NOT_ALLOWED,
                            "Methode " + exchange.getRequestMethod() + " nicht erlaubt")
                    .header("Allow", String.join(", ", allowedMethods));
        }
        return Response.error(HttpStatus.NOT_FOUND, "Route nicht gefunden: " + path);
    }

    private void send(HttpExchange exchange, Response response) throws IOException {
        byte[] bytes = response.getBody().getBytes(StandardCharsets.UTF_8);

        response.getHeaders().forEach((name, value) ->
                exchange.getResponseHeaders().set(name, value));

        int code = response.getStatus().getCode();
        boolean hasBody = bytes.length > 0 && code != 204;

        exchange.sendResponseHeaders(code, hasBody ? bytes.length : -1);

        if (hasBody) {
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        }
        exchange.close();
    }
}