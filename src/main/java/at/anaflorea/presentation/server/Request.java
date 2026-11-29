package at.anaflorea.presentation.server;

import lombok.Getter;

import java.util.Map;

public class Request {

    @Getter
    private final HttpMethod method;
    @Getter
    private final String path;
    private final Map<String, String> queryParams;
    private final Map<String, String> headers;
    @Getter
    private final String body;
    private final Map<String, String> pathParams;

    public Request(HttpMethod method, String path, Map<String, String> queryParams,
                   Map<String, String> headers, String body, Map<String, String> pathParams) {
        this.method = method;
        this.path = path;
        this.queryParams = queryParams;
        this.headers = headers;
        this.body = body;
        this.pathParams = pathParams;
    }

    public String getHeader(String name) {
        return headers.get(name.toLowerCase());
    }

    public String getQueryParam(String name) {
        return queryParams.get(name);
    }

    public String getPathParam(String name) {
        return pathParams.get(name);
    }
}