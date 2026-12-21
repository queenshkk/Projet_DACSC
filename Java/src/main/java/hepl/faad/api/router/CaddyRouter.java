package hepl.faad.api.router;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hepl.faad.api.controller.AuthController;
import hepl.faad.api.controller.CaddyController;
import hepl.faad.api.exception.ApiException;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Trace;

import java.io.IOException;

public class CaddyRouter implements HttpHandler {
    private final CaddyController caddyController;
    private final AuthController authController;

    public CaddyRouter(CaddyController caddyController, AuthController authController)
    {
        this.caddyController = caddyController;
        this.authController = authController;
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


            if (path.equals("/api/cart"))
            {
                if (method.equals("GET"))
                {
                    Integer numeroClient = authController.requireAuthentication(exchange);

                    Trace.log("ROUTER", "GET /api/cart -> CaddyController.getAll()");

                    caddyController.getAll(exchange, numeroClient);
                    return;
                }

                if (method.equals("DELETE"))
                {
                    Integer numeroClient = authController.requireAuthentication(exchange);

                    Trace.log("ROUTER", "DELETE /api/cart -> CaddyController.cleanCaddy()");

                    caddyController.cleanCaddy(exchange, numeroClient);
                    return;
                }

                throw new ApiException(405, "Methode HTTP non autorisée pour /api/cart");
            }

            if (path.equals("/api/cart/items"))
            {
                if (method.equals("POST"))
                {
                    Integer numeroClient = authController.requireAuthentication(exchange);

                    Trace.log("ROUTER", "POST /api/cart/items -> CaddyController.addCaddy()");

                    caddyController.addCaddy(exchange, numeroClient);
                    return;
                }

                throw new ApiException(405, "Methode HTTP non autorisee pour /api/cart/items");
            }


            Integer bookId = extractId(path, "/api/cart/items/");

            if (bookId != null)
            {
                if (method.equals("PUT"))
                {
                    Integer numeroClient = authController.requireAuthentication(exchange);

                    Trace.log("ROUTER", "PUT /api/cart/items/{bookId} -> CaddyController.updateQuantity()");

                    caddyController.updateQuantity(exchange, numeroClient, bookId);
                    return;
                }

                if (method.equals("DELETE"))
                {
                    Integer numeroClient = authController.requireAuthentication(exchange);

                    Trace.log("ROUTER", "DELETE /api/cart/items/{bookId} -> CaddyController.deleteCaddy()");

                    caddyController.deleteCaddy(exchange, numeroClient, bookId);
                    return;
                }

                throw new ApiException(405, "Methode HTTP non autorisee pour /api/cart/items/{bookId}");
            }


            if (path.equals("/api/cart/purchase"))
            {
                if (method.equals("POST"))
                {
                    Integer numeroClient = authController.requireAuthentication(exchange);

                    Trace.log("ROUTER", "POST /api/cart/purchase -> CaddyController.payCaddy()");

                    caddyController.payCaddy(exchange, numeroClient);
                    return;
                }

                throw new ApiException(405, "Methode HTTP non autorisee pour /api/cart/purchase");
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
