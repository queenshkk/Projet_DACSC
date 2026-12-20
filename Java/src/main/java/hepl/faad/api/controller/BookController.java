package hepl.faad.api.controller;

import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.service.BookService;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Json;
import hepl.faad.model.entity.Book;
import hepl.faad.model.viewmodel.BookSearchVM;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Map;

public class BookController {
    private final BookService service;

    public BookController(BookService service)
    {
        this.service = service;
    }

    public void rechercher(HttpExchange exchange) throws IOException
    {
        Map<String, String> query = HttpUtils.parseQuery(exchange.getRequestURI().getRawQuery());

        BookSearchVM criteres = new BookSearchVM();
        criteres.setTitle(query.get("title"));
        criteres.setAuthorLastName(query.get("authorLastName"));
        criteres.setAuthorFirstName(query.get("authorFirstName"));
        criteres.setSubjectName(query.get("subject"));

        String prixMax = query.get("maxPrice");

        if (prixMax != null && !prixMax.isBlank())
        {
            try
            {
                criteres.setMaxPrice(Double.parseDouble(prixMax));
            }
            catch (NumberFormatException ex)
            {
                exchange.sendResponseHeaders(400, -1);
                exchange.close();
                return;
            }
        }

        ArrayList<Book> livres = service.rechercher(criteres);

        String reponse = Json.GSON.toJson(livres);
        byte[] donnees = reponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");

        exchange.sendResponseHeaders(200, donnees.length);
        exchange.getResponseBody().write(donnees);
        exchange.close();
    }

    public void rechercherParId(HttpExchange exchange, int id) throws IOException
    {
        Book livre = service.rechercherParId(id);

        if (livre == null)
        {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
            return;
        }

        String reponse = Json.GSON.toJson(livre);
        byte[] donnees = reponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");

        exchange.sendResponseHeaders(200, donnees.length);
        exchange.getResponseBody().write(donnees);
        exchange.close();
    }
}
