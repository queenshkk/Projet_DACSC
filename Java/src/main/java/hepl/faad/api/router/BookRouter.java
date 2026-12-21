package hepl.faad.api.router;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hepl.faad.api.controller.BookController;
import hepl.faad.api.exception.ApiException;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Trace;

import java.io.IOException;

public class BookRouter implements HttpHandler {
    private final BookController bookController;

    public BookRouter(BookController bookController)
    {
        this.bookController = bookController;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException
    {
        try
        {
            String method = exchange.getRequestMethod().toUpperCase();
            String path = exchange.getRequestURI().getPath();

            Trace.log("HTTP", method + " " + exchange.getRequestURI());

            if (method.equals("OPTIONS"))
            {
                HttpUtils.sendOptions(exchange);
                return;
            }

            if (path.equals("/api/books"))
            {
                if (method.equals("GET"))
                {
                    Trace.log("ROUTER", "GET /api/books -> BookController.getAll()");

                    bookController.getAll(exchange);
                    return;
                }

                throw new ApiException(405, "Methode HTTP non autorisee pour /api/books");
            }


            Integer bookId = extractId(path, "/api/books/");

            if (bookId != null)
            {
                if (method.equals("GET"))
                {
                    Trace.log("ROUTER", "GET /api/books/{id} -> BookController.getById()");

                    bookController.getById(exchange, bookId);
                    return;
                }

                throw new ApiException(405, "Methode HTTP non autorisee pour /api/books/{id}");
            }

            throw new ApiException(404, "Ressource introuvable : " + path);
        }
        catch (ApiException e)
        {
            Trace.log("HTTP", "Reponse " + e.getStatusCode() + " - " + e.getMessage());

            HttpUtils.sendError(exchange, e.getStatusCode(), e.getMessage());
        }
        catch (Exception e)
        {
            e.printStackTrace();

            Trace.log("HTTP", "Reponse 500 - Erreur interne du serveur");

            HttpUtils.sendError(exchange, 500, "Erreur interne du serveur");
        }
    }

    private Integer extractId(String path, String prefix)
    {
        if (!path.startsWith(prefix))
        {
            return null;
        }

        String value = path.substring(prefix.length());

        try
        {
            return Integer.parseInt(value);
        }
        catch (NumberFormatException e)
        {
            return null;
        }
    }
}
