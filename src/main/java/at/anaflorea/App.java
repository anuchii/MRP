package at.anaflorea;

import at.anaflorea.presentation.server.MrpServer;

import java.io.IOException;

public class App {
     static void main(String[] args)  {
        String portEnv = System.getenv("MRP_PORT");
        int port;
        if (portEnv == null || portEnv.isBlank()) {
            port = 8080;
        } else {
            port = Integer.parseInt(portEnv);
        }
        try {
            new MrpServer(port).start();
        } catch (IOException e) {
            System.err.println("Server konnte nicht starten: " + e.getMessage());
            System.exit(1);
        }

        System.out.println("MRP läuft auf http://localhost:" + port);
    }
}
