package hepl.faad.api.controller;

import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.service.BookService;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Json;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Book;
import hepl.faad.model.viewmodel.BookSearchVM;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService)
    {
        this.bookService = bookService;
    }

    public void getAll(HttpExchange exchange) throws IOException
    {
        Map<String, String> params = HttpUtils.parseQuery(exchange.getRequestURI().getRawQuery());

        BookSearchVM criteres = new BookSearchVM();

        Integer id = HttpUtils.parseOptionalInteger(params.get("id"), "id");

        criteres.setId(id);
        criteres.setTitle(params.get("title"));
        criteres.setAuthorLastName(params.get("authorLastName"));
        criteres.setAuthorFirstName(params.get("authorFirstName"));
        criteres.setSubjectName(params.get("subjectName"));

        BigDecimal maxPrice = HttpUtils.parseOptionalBigDecimal(params.get("maxPrice"), "maxPrice");

        if (maxPrice != null)
        {
            criteres.setMaxPrice(maxPrice.doubleValue());
        }

        Trace.log("CONTROLLER", "BookController.getAll() -> appel du Service");

        List<Book> books = bookService.getAll(criteres);

        Trace.log("CONTROLLER", "Retour du Service : " + books.size() + " livre(s)");

        HttpUtils.sendJson(exchange, 200, books);
    }

    public void getById(HttpExchange exchange, int id) throws IOException
    {
        Trace.log("CONTROLLER", "BookController.getById(" + id + ") -> appel du Service");

        Book book = bookService.findById(id);

        HttpUtils.sendJson(exchange, 200, book);
    }

}
