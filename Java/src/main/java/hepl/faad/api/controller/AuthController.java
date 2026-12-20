package hepl.faad.api.controller;

import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.dto.LoginRequest;
import hepl.faad.api.dto.RegisterRequest;
import hepl.faad.api.service.AuthService;
import hepl.faad.api.util.Json;
import hepl.faad.model.entity.Client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service)
    {
        this.service = service;
    }

    public void register(HttpExchange exchange) throws IOException
    {
        try
        {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

            RegisterRequest request = Json.GSON.fromJson(body, RegisterRequest.class);

            if (request == null)
            {
                throw new IllegalArgumentException("Données manquantes");
            }

            Client client = service.inscrire(request.getLastName(), request.getFirstName());

            String reponse = Json.GSON.toJson(client);
            byte[] donnees = reponse.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");

            exchange.sendResponseHeaders(201, donnees.length);
            exchange.getResponseBody().write(donnees);
            exchange.close();
        }
        catch (IllegalArgumentException | JsonParseException ex)
        {
            exchange.sendResponseHeaders(400, -1);
            exchange.close();
        }
        catch (Exception ex)
        {
            System.err.println("Erreur inscription : " + ex.getMessage());

            exchange.sendResponseHeaders(500, -1);
            exchange.close();
        }
    }

    public void login(HttpExchange exchange) throws IOException
    {
        try
        {
            String body = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            LoginRequest request = Json.GSON.fromJson(body, LoginRequest.class);

            if (request == null)
            {
                throw new IllegalArgumentException("Données manquantes");
            }

            Client client = service.connecter(
                    request.getLastName(),
                    request.getFirstName(),
                    request.getClientNumber()
            );

            String token = service.creerToken(client);

            String reponse = Json.GSON.toJson(java.util.Map.of("token", token));

            byte[] donnees = reponse.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");

            exchange.sendResponseHeaders(200, donnees.length);
            exchange.getResponseBody().write(donnees);
        }
        catch (IllegalArgumentException | JsonParseException ex)
        {
            exchange.sendResponseHeaders(401, -1);
        }
        catch (Exception ex)
        {
            System.err.println("Erreur login : " + ex.getMessage());
            exchange.sendResponseHeaders(500, -1);
        }
        finally
        {
            exchange.close();
        }
    }

    public void logout(HttpExchange exchange) throws IOException
    {
        String autorisation = exchange.getRequestHeaders()
                .getFirst("Authorization");

        if (autorisation == null ||
                !autorisation.startsWith("Bearer "))
        {
            exchange.sendResponseHeaders(401, -1);
            exchange.close();
            return;
        }

        String token = autorisation.substring(7);

        if (!service.tokenValide(token))
        {
            exchange.sendResponseHeaders(401, -1);
            exchange.close();
            return;
        }

        service.deconnecter(token);

        exchange.sendResponseHeaders(204, -1);
        exchange.close();
    }
}
