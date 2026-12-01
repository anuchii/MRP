package at.anaflorea.presentation.controller;

import at.anaflorea.dto.Credentials;
import at.anaflorea.presentation.server.HttpStatus;
import at.anaflorea.presentation.server.Request;
import at.anaflorea.presentation.server.Response;
import at.anaflorea.service.UserService;

import java.util.Map;

public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public Response register(Request request) {
        Credentials c = Json.read(request.getBody(), Credentials.class);
        if (isInvalid(c)) {
            return Response.error(HttpStatus.BAD_REQUEST, "Username und Passwort erforderlich");
        }
        if (userService.register(c.username(), c.password()).isEmpty()) {
            return Response.error(HttpStatus.CONFLICT, "Username existiert bereits");
        }
        return Response.json(HttpStatus.CREATED, Json.write(Map.of("message", "User registriert")));
    }

    public Response login(Request request) {
        Credentials c = Json.read(request.getBody(), Credentials.class);
        if (isInvalid(c)) {
            return Response.error(HttpStatus.BAD_REQUEST, "Username und Passwort erforderlich");
        }
        return userService.login(c.username(), c.password())
                .map(token -> Response.json(HttpStatus.OK, Json.write(Map.of("token", token))))
                .orElse(Response.error(HttpStatus.UNAUTHORIZED, "Ungültige Anmeldedaten"));
    }

    private boolean isInvalid(Credentials c) {
        return c == null
                || c.username() == null || c.username().isBlank()
                || c.password() == null || c.password().isBlank();
    }
}