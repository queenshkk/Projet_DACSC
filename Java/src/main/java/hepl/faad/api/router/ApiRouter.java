package hepl.faad.api.router;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hepl.faad.api.controller.*;

import java.io.IOException;

public class ApiRouter implements HttpHandler {
    private final BookController bookController;
    private final AuthorController authorController;
    private final SubjectController subjectController;
    private final AuthController authController;
    private final CaddyController caddyController;

    public ApiRouter(BookController bookController,
                     AuthorController authorController,
                     SubjectController subjectController,
                     AuthController authController,
                     CaddyController caddyController)
    {
        this.bookController = bookController;
        this.authorController = authorController;
        this.subjectController = subjectController;
        this.authController = authController;
        this.caddyController = caddyController;
    }


    @Override
    public void handle(HttpExchange exchange) throws IOException
    {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "http://localhost:5173");

        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");

        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");

        if (exchange.getRequestMethod().equals("OPTIONS"))
        {
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        String chemin = exchange.getRequestURI().getPath();
        String methode = exchange.getRequestMethod();

        if (chemin.equals("/api/books") && methode.equals("GET"))
        {
            bookController.rechercher(exchange);
        }
        else if (chemin.startsWith("/api/books/") && methode.equals("GET"))
        {
            try
            {
                int id = Integer.parseInt(chemin.substring("/api/books/".length()));
                bookController.rechercherParId(exchange, id);
            }
            catch (NumberFormatException ex)
            {
                exchange.sendResponseHeaders(400, -1);
                exchange.close();
            }
        }
        else if (chemin.equals("/api/authors") && methode.equals("GET"))
        {
            authorController.rechercher(exchange);
        }
        else if (chemin.equals("/api/subjects") && methode.equals("GET"))
        {
            subjectController.rechercher(exchange);
        }
        else if (chemin.equals("/api/auth/register") && methode.equals("POST"))
        {
            authController.register(exchange);
        }
        else if (chemin.equals("/api/auth/login") && methode.equals("POST"))
        {
            authController.login(exchange);
        }
        else if (chemin.equals("/api/auth/logout") && methode.equals("POST"))
        {
            authController.logout(exchange);
        }
        else if (chemin.equals("/api/cart") && methode.equals("GET"))
        {
            caddyController.rechercher(exchange);
        }
        else if (chemin.equals("/api/cart/items") && methode.equals("POST"))
        {
            caddyController.ajouter(exchange);
        }
        else if (chemin.startsWith("/api/cart/items/") && methode.equals("PUT"))
        {
            try
            {
                String idTexte = chemin.substring("/api/cart/items/".length());
                Integer bookId = Integer.parseInt(idTexte);

                caddyController.modifierQuantite(exchange, bookId);
            }
            catch (NumberFormatException ex)
            {
                exchange.sendResponseHeaders(400, -1);
                exchange.close();
            }
        }
        else if (chemin.startsWith("/api/cart/items/") && methode.equals("DELETE"))
        {
            try
            {
                String idTexte = chemin.substring("/api/cart/items/".length());
                Integer bookId = Integer.parseInt(idTexte);

                caddyController.supprimer(exchange, bookId);
            }
            catch (NumberFormatException ex)
            {
                exchange.sendResponseHeaders(400, -1);
                exchange.close();
            }
        }
        else if (chemin.equals("/api/cart") && methode.equals("DELETE"))
        {
            caddyController.vider(exchange);
        }
        else if (chemin.equals("/api/cart/purchase") && methode.equals("POST"))
        {
            caddyController.acheter(exchange);
        }
        else
        {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
        }
    }
}

