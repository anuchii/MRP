package at.anaflorea.presentation.server;

@FunctionalInterface
public interface RouteHandler {
    Response handle(Request request) throws Exception;
}