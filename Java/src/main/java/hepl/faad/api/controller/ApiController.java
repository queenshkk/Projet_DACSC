package hepl.faad.api.controller;

import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class ApiController {
    public void home(HttpExchange exchange) throws IOException
    {
        String reponse = "API REST DACSC";
        byte[] donnees = reponse.getBytes(StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(200, donnees.length);
        exchange.getResponseBody().write(donnees);
        exchange.close();
    }
}
