package hepl.faad.api.controller;

import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.dto.AddCaddyItemRequest;
import hepl.faad.api.dto.UpdateCaddyItemRequest;
import hepl.faad.api.service.AuthService;
import hepl.faad.api.service.CaddyService;
import hepl.faad.api.util.Json;
import hepl.faad.model.entity.CaddyItem;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class CaddyController {
    private final CaddyService caddyService;
    private final AuthService authService;

    public CaddyController(CaddyService caddyService, AuthService authService)
    {
        this.caddyService = caddyService;
        this.authService = authService;
    }

    public void rechercher(HttpExchange exchange) throws IOException
    {
        String autorisation = exchange.getRequestHeaders().getFirst("Authorization");

        if (autorisation == null || !autorisation.startsWith("Bearer "))
        {
            exchange.sendResponseHeaders(401, -1);
            exchange.close();
            return;
        }

        String token = autorisation.substring(7);
        Integer numeroClient = authService.getNumeroClient(token);

        if (numeroClient == null)
        {
            exchange.sendResponseHeaders(401, -1);
            exchange.close();
            return;
        }

        ArrayList<CaddyItem> livres = caddyService.rechercher(numeroClient);
        String reponse = Json.GSON.toJson(livres);
        byte[] donnees = reponse.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");

        exchange.sendResponseHeaders(200, donnees.length);
        exchange.getResponseBody().write(donnees);
        exchange.close();
    }

    public void ajouter(HttpExchange exchange) throws IOException
    {
        try
        {
            String autorisation = exchange.getRequestHeaders().getFirst("Authorization");

            if (autorisation == null || !autorisation.startsWith("Bearer "))
            {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            String token = autorisation.substring(7);
            Integer numeroClient = authService.getNumeroClient(token);

            if (numeroClient == null)
            {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

            AddCaddyItemRequest request = Json.GSON.fromJson(body, AddCaddyItemRequest.class);

            if (request == null)
            {
                exchange.sendResponseHeaders(400, -1);
                return;
            }

            caddyService.ajouter(numeroClient, request.getBookId(), request.getQuantity());

            exchange.sendResponseHeaders(204, -1);
        }
        catch (IllegalArgumentException ex)
        {
            System.err.println("Erreur ajout panier : " + ex.getMessage());
            exchange.sendResponseHeaders(400, -1);
        }
        catch (Exception ex)
        {
            System.err.println("Erreur ajout panier : " + ex.getMessage());
            exchange.sendResponseHeaders(500, -1);
        }
        finally
        {
            exchange.close();
        }
    }
    public void modifierQuantite(HttpExchange exchange, Integer bookId) throws IOException
    {
        try
        {
            String autorisation = exchange.getRequestHeaders().getFirst("Authorization");

            if (autorisation == null || !autorisation.startsWith("Bearer "))
            {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            String token = autorisation.substring(7);
            Integer numeroClient = authService.getNumeroClient(token);

            if (numeroClient == null)
            {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

            UpdateCaddyItemRequest request = Json.GSON.fromJson(body, UpdateCaddyItemRequest.class);

            if (request == null)
            {
                exchange.sendResponseHeaders(400, -1);
                return;
            }

            caddyService.modifierQuantite(numeroClient, bookId, request.getQuantity());

            exchange.sendResponseHeaders(204, -1);
        }
        catch (IllegalArgumentException ex)
        {
            System.err.println("Erreur modification panier : " + ex.getMessage());
            exchange.sendResponseHeaders(400, -1);
        }
        catch (Exception ex)
        {
            System.err.println("Erreur modification panier : " + ex.getMessage());
            exchange.sendResponseHeaders(500, -1);
        }
        finally
        {
            exchange.close();
        }
    }

    public void supprimer(HttpExchange exchange, Integer bookId) throws IOException
    {
        try
        {
            String autorisation = exchange.getRequestHeaders().getFirst("Authorization");

            if (autorisation == null || !autorisation.startsWith("Bearer "))
            {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            String token = autorisation.substring(7);
            Integer numeroClient = authService.getNumeroClient(token);

            if (numeroClient == null)
            {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            caddyService.supprimer(numeroClient, bookId);

            exchange.sendResponseHeaders(204, -1);
        }
        catch (IllegalArgumentException ex)
        {
            System.err.println("Erreur suppression panier : " + ex.getMessage());
            exchange.sendResponseHeaders(400, -1);
        }
        catch (Exception ex)
        {
            System.err.println("Erreur suppression panier : " + ex.getMessage());
            exchange.sendResponseHeaders(500, -1);
        }
        finally
        {
            exchange.close();
        }
    }

    public void vider(HttpExchange exchange) throws IOException
    {
        try
        {
            String autorisation = exchange.getRequestHeaders().getFirst("Authorization");

            if (autorisation == null || !autorisation.startsWith("Bearer "))
            {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            String token = autorisation.substring(7);
            Integer numeroClient = authService.getNumeroClient(token);

            if (numeroClient == null)
            {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            caddyService.vider(numeroClient);

            exchange.sendResponseHeaders(204, -1);
        }
        catch (Exception ex)
        {
            System.err.println("Erreur annulation panier : " + ex.getMessage());
            exchange.sendResponseHeaders(500, -1);
        }
        finally
        {
            exchange.close();
        }
    }

    public void acheter(HttpExchange exchange) throws IOException
    {
        try
        {
            String autorisation = exchange.getRequestHeaders().getFirst("Authorization");

            if (autorisation == null || !autorisation.startsWith("Bearer "))
            {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            String token = autorisation.substring(7);
            Integer numeroClient = authService.getNumeroClient(token);

            if (numeroClient == null)
            {
                exchange.sendResponseHeaders(401, -1);
                return;
            }

            caddyService.acheter(numeroClient);

            exchange.sendResponseHeaders(204, -1);
        }
        catch (IllegalArgumentException ex)
        {
            System.err.println("Erreur achat : " + ex.getMessage());
            exchange.sendResponseHeaders(400, -1);
        }
        catch (Exception ex)
        {
            System.err.println("Erreur achat : " + ex.getMessage());
            exchange.sendResponseHeaders(500, -1);
        }
        finally
        {
            exchange.close();
        }
    }

}
