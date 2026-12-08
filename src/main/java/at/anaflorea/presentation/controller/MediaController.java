package at.anaflorea.presentation.controller;

import at.anaflorea.dto.MediaRequest;
import at.anaflorea.model.MediaEntry;
import at.anaflorea.model.User;
import at.anaflorea.presentation.server.HttpStatus;
import at.anaflorea.presentation.server.Request;
import at.anaflorea.presentation.server.Response;
import at.anaflorea.security.Authenticator;
import at.anaflorea.service.MediaService;

import java.util.Optional;
import java.util.UUID;

public class MediaController {
    private final MediaService mediaService;
    private final Authenticator authenticator;

    public MediaController(MediaService mediaService, Authenticator authenticator) {
        this.mediaService = mediaService;
        this.authenticator = authenticator;
    }

    // TODO: Token-Prüfung zentral im Router statt am Anfang jeder Methode (Wiederholung)
    public Response getAll(Request request) {
        if (currentUser(request).isEmpty()) {
            return unauthorized();
        }
        return Response.json(HttpStatus.OK, Json.write(mediaService.getAll()));
    }

    public Response getById(Request request) {
        if (currentUser(request).isEmpty()) {
            return unauthorized();
        }
        return findMedia(request)
                .map(media -> Response.json(HttpStatus.OK, Json.write(media)))
                .orElse(notFound());
    }

    public Response create(Request request) {
        User user = currentUser(request).orElse(null);
        if (user == null) {
            return unauthorized();
        }
        MediaRequest input = Json.read(request.getBody(), MediaRequest.class);
        if (isInvalid(input)) {
            return badRequest();
        }
        return mediaService.create(input, user)
                .map(media -> Response.json(HttpStatus.CREATED, Json.write(media)))
                .orElse(badRequest());
    }

    public Response update(Request request) {
        User user = currentUser(request).orElse(null);
        if (user == null) {
            return unauthorized();
        }
        MediaEntry existing = findMedia(request).orElse(null);
        if (existing == null) {
            return notFound();
        }
        // TODO: Ersteller-Regel ist Geschäftslogik -> in den MediaService verschieben
        if (!mediaService.isCreator(existing, user)) {
            return Response.error(HttpStatus.FORBIDDEN, "Nur der Ersteller darf das ändern");
        }
        MediaRequest input = Json.read(request.getBody(), MediaRequest.class);
        if (isInvalid(input)) {
            return badRequest();
        }
        return mediaService.update(existing, input)
                .map(media -> Response.json(HttpStatus.OK, Json.write(media)))
                .orElse(badRequest());
    }

    public Response delete(Request request) {
        User user = currentUser(request).orElse(null);
        if (user == null) {
            return unauthorized();
        }
        MediaEntry existing = findMedia(request).orElse(null);
        if (existing == null) {
            return notFound();
        }
        // TODO: Ersteller-Regel ist Geschäftslogik -> in den MediaService verschieben
        if (!mediaService.isCreator(existing, user)) {
            return Response.error(HttpStatus.FORBIDDEN, "Nur der Ersteller darf das löschen");
        }
        mediaService.delete(existing);
        return Response.empty(HttpStatus.NO_CONTENT);
    }

    private Optional<User> currentUser(Request request) {
        return authenticator.authenticate(request.getHeader("Authorization"));
    }

    private Optional<MediaEntry> findMedia(Request request) {
        try {
            return mediaService.getById(UUID.fromString(request.getPathParam("mediaId")));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    private boolean isInvalid(MediaRequest input) {
        return input == null || input.mediaType() == null
                || input.title() == null || input.title().isBlank();
    }

    private Response unauthorized() {
        return Response.error(HttpStatus.UNAUTHORIZED, "Token fehlt oder ungültig");
    }

    private Response notFound() {
        return Response.error(HttpStatus.NOT_FOUND, "Media nicht gefunden");
    }

    private Response badRequest() {
        return Response.error(HttpStatus.BAD_REQUEST, "Ungültige Media-Daten");
    }
}