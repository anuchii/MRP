package at.anaflorea.presentation.server;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class MrpServer {
    private final HttpServer server;
    private final Router router = new Router();


    public MrpServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
    registerRoutes();
    server.createContext("/", router);
    server.setExecutor(Executors.newFixedThreadPool(10));
    }

    private void registerRoutes() {
        router.get("/api/health", req ->
                Response.json(HttpStatus.OK, "{\"status\":\"ok\"}"));

        router.get("/api/hello/{name}", req ->
                Response.text(HttpStatus.OK, "Hallo " + req.getPathParam("name")));

        router.post("/api/echo", req ->
                Response.text(HttpStatus.OK, req.getBody()));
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
