package hepl.faad.api.controller;

import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.service.SubjectService;
import hepl.faad.api.util.Json;
import hepl.faad.model.entity.Subject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class SubjectController {
    private final SubjectService service;

    public SubjectController(SubjectService service)
    {
        this.service = service;
    }

    public void rechercher(HttpExchange exchange) throws IOException
    {
        ArrayList<Subject> sujets = service.rechercher();

        String reponse = Json.GSON.toJson(sujets);
        byte[] donnees = reponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");

        exchange.sendResponseHeaders(200, donnees.length);
        exchange.getResponseBody().write(donnees);
        exchange.close();
    }
}
