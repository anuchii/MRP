package at.anaflorea;


import at.anaflorea.model.Game;
import at.anaflorea.model.Movie;
import at.anaflorea.model.Series;
import at.anaflorea.presentation.server.MrpServer;

import java.io.IOException;

public class App {
    public static void main(String[] args)  {
        try {
            new MrpServer(8080).start();
        } catch (IOException e) {
            System.err.println("Server konnte nicht starten: " +e.getMessage());
            System.exit(1);
        }
        System.out.println("MRP läuft auf http://localhost:8080");
    }
}
