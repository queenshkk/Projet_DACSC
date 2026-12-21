package hepl.faad.api.router;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import hepl.faad.api.controller.SubjectController;
import hepl.faad.api.exception.ApiException;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Trace;

import java.io.IOException;

public class SubjectRouter implements HttpHandler {
    private final SubjectController subjectController;

    public SubjectRouter(SubjectController subjectController)
    {
        this.subjectController = subjectController;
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

            if (path.equals("/api/subjects"))
            {
                if (method.equals("GET"))
                {
                    Trace.log("ROUTER", "GET /api/subjects -> SubjectController.getAll()");

                    subjectController.getAll(exchange);
                    return;
                }

                throw new ApiException(405, "Methode HTTP non autorisee pour /api/subjects");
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
