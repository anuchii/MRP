package at.anaflorea.presentation.server;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.*;

class MrpServerTest {

    private static final int PORT = 18080;   // anderer Port als 8080, damit nichts kollidiert
    private static MrpServer server;
    private static final HttpClient client = HttpClient.newHttpClient();

    @BeforeAll
    static void startServer() throws Exception {
        server = new MrpServer(PORT);
        server.start();
    }

    @AfterAll
    static void stopServer() {
        server.stop();   // nur falls dein MrpServer so eine Methode hat
    }

    @Test
    void serverAntwortet() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + PORT + "/"))
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Server lebt und hat keinen internen Fehler geworfen
        assertTrue(response.statusCode() < 500, "Status war " + response.statusCode());
    }
}