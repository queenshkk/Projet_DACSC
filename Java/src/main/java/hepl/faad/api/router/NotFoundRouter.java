package hepl.faad.api.router;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Trace;

import java.io.IOException;

public class NotFoundRouter implements HttpHandler {
    @Override public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod().toUpperCase();
        String path = exchange.getRequestURI().getPath();
        Trace.log("HTTP", method + " " + exchange.getRequestURI());
        if ("OPTIONS".equals(method)) {
            HttpUtils.sendOptions(exchange);
            return;
        }

        Trace.log("HTTP", "reponse 404 - Ressource introuvable : " + path);
        HttpUtils.sendError(exchange, 404, "Ressource introuvable : " + path);
    }
}
