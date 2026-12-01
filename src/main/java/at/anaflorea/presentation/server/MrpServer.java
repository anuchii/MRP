package at.anaflorea.presentation.server;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class MrpServer {
    private final HttpServer server;


    public MrpServer(int port, Router router) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
    server.createContext("/", router);
    server.setExecutor(Executors.newFixedThreadPool(10));
    }

    public void start(){
        server.start();
    }

    public void stop(){
        server.stop(0);
    }

    public int getPort(){
        return server.getAddress().getPort();
    }
}
