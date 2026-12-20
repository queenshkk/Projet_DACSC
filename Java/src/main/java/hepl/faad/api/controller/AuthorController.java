package hepl.faad.api.controller;

import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.service.AuthorService;
import hepl.faad.api.util.Json;
import hepl.faad.model.entity.Author;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class AuthorController {
    private final AuthorService service;

    public AuthorController(AuthorService service)
    {
        this.service = service;
    }

    public void rechercher(HttpExchange exchange) throws IOException
    {
        ArrayList<Author> auteurs = service.rechercher();

        String reponse = Json.GSON.toJson(auteurs);
        byte[] donnees = reponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");

        exchange.sendResponseHeaders(200, donnees.length);
        exchange.getResponseBody().write(donnees);
        exchange.close();
    }


}
