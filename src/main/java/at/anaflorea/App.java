package at.anaflorea;

import at.anaflorea.dal.Database;
import at.anaflorea.dal.MediaRepository;
import at.anaflorea.dal.UserRepository;
import at.anaflorea.presentation.controller.MediaController;
import at.anaflorea.presentation.controller.UserController;
import at.anaflorea.presentation.server.MrpServer;
import at.anaflorea.presentation.server.Router;
import at.anaflorea.security.PasswordHasher;
import at.anaflorea.security.TokenService;
import at.anaflorea.service.MediaService;
import at.anaflorea.service.UserService;

import java.io.IOException;

public class App {
    static void main() {
        int port = readPort();

        // Data Access Layer
        // TODO: DB-Parameter über Umgebungsvariablen (angefangen, liegt im git stash)
        Database database = new Database(
                "jdbc:postgresql://localhost:5433/mrp", "mrp", "mrp");
        UserRepository userRepository = new UserRepository(database);
        MediaRepository mediaRepository = new MediaRepository(database);
        // Security
        TokenService tokenService = new TokenService();
        PasswordHasher passwordHasher = new PasswordHasher();
        // Business Layer
        UserService userService = new UserService(userRepository, tokenService, passwordHasher);
        MediaService mediaService = new MediaService(mediaRepository);

        // Presentation Layer
        UserController userController = new UserController(userService);
        MediaController mediaController = new MediaController(mediaService, userService);

        // Routen registrieren
        Router router = new Router();
        router.post("/api/users/register", userController::register);
        router.post("/api/users/login", userController::login);

        router.get("/api/media", mediaController::getAll);
        router.post("/api/media", mediaController::create);
        router.get("/api/media/{mediaId}", mediaController::getById);
        router.put("/api/media/{mediaId}", mediaController::update);
        router.delete("/api/media/{mediaId}", mediaController::delete);

        try {
            new MrpServer(port, router).start();
            System.out.println("MRP läuft auf http://localhost:" + port);
        } catch (IOException e) {
            System.err.println("Server konnte nicht starten: " + e.getMessage());
            System.exit(1);
        }
    }

    private static int readPort() {
        String portEnv = env("MRP_PORT", "8080");
        return Integer.parseInt(portEnv);
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return value;
    }
}