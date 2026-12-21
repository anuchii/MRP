package at.anaflorea.presentation.server;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class RouteTest {
    private static final RouteHandler DUMMY_HANDLER = request -> null;

    @Test
    void match_pathWithPlaceholder_returnsParamValue() {
        Route route = new Route(HttpMethod.GET, "/api/media/{mediaId}", DUMMY_HANDLER);

        Optional<Map<String, String>> result = route.match("/api/media/123");

        assertTrue(result.isPresent());
        assertEquals("123", result.get().get("mediaId"));
    }

    @Test
    void match_exactPath_returnsEmptyMap() {

        Route route = new Route(HttpMethod.POST, "/api/users/login", DUMMY_HANDLER);


        Optional<Map<String, String>> result = route.match("/api/users/login");

        assertTrue(result.isPresent());
        assertTrue(result.get().isEmpty());
    }

    @Test
    void match_differentLength_returnsEmpty() {
        Route route = new Route(HttpMethod.GET, "/api/media/{mediaId}", DUMMY_HANDLER);

        Optional<Map<String, String>> result = route.match("/api/media");

        assertFalse(result.isPresent());
        //assertTrue(result.isEmpty() --> gleichwertig zur oberen Assert

    }

    @Test
    void match_differentFixedPart_returnEmpty() {
        Route route = new Route(HttpMethod.GET, "/api/media/{mediaId}", DUMMY_HANDLER);

        Optional<Map<String, String>> result = route.match("/api/users/123");

        assertTrue(result.isEmpty());
    }

    @Test
    void match_encodedValue_isDecoded() {
        Route route = new Route(HttpMethod.GET, "/api/media/title/{title}", DUMMY_HANDLER);

        Optional<Map<String, String>> result = route.match("/api/media/title/Star%20Wars");

        assertTrue(result.isPresent());
        assertEquals("Star Wars", result.get().get("title"));
    }
}
