package hepl.faad.api.router;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hepl.faad.api.controller.AuthController;
import hepl.faad.api.exception.ApiException;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Trace;

import java.io.IOException;

public class AuthRouter implements HttpHandler {
    private final AuthController authController;

    public AuthRouter(AuthController authController)
    {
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

            if (path.equals("/api/auth/register"))
            {
                if (method.equals("POST"))
                {
                    Trace.log("ROUTER", "POST /api/auth/register -> AuthController.register()");

                    authController.register(exchange);
                    return;
                }

                throw new ApiException(405, "Methode HTTP non autorisee pour /api/auth/register");
            }

            if (path.equals("/api/auth/login"))
            {
                if (method.equals("POST"))
                {
                    Trace.log("ROUTER", "POST /api/auth/login -> AuthController.login()");

                    authController.login(exchange);
                    return;
                }

                throw new ApiException(405, "Methode HTTP non autorisee pour /api/auth/login");
            }

            if (path.equals("/api/auth/logout"))
            {
                if (method.equals("POST"))
                {
                    Trace.log("ROUTER", "POST /api/auth/logout -> AuthController.logout()");

                    authController.logout(exchange);
                    return;
                }

                throw new ApiException(405, "Methode HTTP non autorisee pour /api/auth/logout");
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
}
