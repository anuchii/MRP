package at.anaflorea.presentation.server;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

public class MrpServer {
    private final HttpServer server;

    public MrpServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/api", exchange -> {
           String json ="{\"method\":\"" +exchange.getRequestMethod()
                   + "\",\"path\":\"" +exchange.getRequestURI().getPath() + "\"}";
           byte[] bytes = json.getBytes(StandardCharsets.UTF_8);

           exchange.getResponseHeaders().set("Content-Type", "application/json");
           exchange.sendResponseHeaders(200, bytes.length);
           try(OutputStream outputStream = exchange.getResponseBody()){
               outputStream.write(bytes);
           }
        });
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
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
