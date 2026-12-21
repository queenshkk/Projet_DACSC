package hepl.faad.api.controller;

import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.service.AuthorService;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Author;

import java.io.IOException;
import java.util.List;

public class AuthorController {
    private final AuthorService authorService;

    public AuthorController(AuthorService authorService)
    {
        this.authorService = authorService;
    }

    public void getAll(HttpExchange exchange) throws IOException
    {
        Trace.log("CONTROLLER", "AuthorController.getAll() -> appel du Service");
        List<Author> authors = authorService.findAll();

        Trace.log("CONTROLLER", "Retour du Service : " + authors.size() + " auteur(s) -> JSON / HTTP 200");

        HttpUtils.sendJson(exchange, 200, authors);
    }


}
