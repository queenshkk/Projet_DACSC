package hepl.faad.api.controller;

import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.dto.LoginRequest;
import hepl.faad.api.dto.RegisterRequest;
import hepl.faad.api.exception.UnauthorizedException;
import hepl.faad.api.service.AuthService;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Client;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService)
    {
        this.authService = authService;
    }

    public void register(HttpExchange exchange) throws IOException
    {
        RegisterRequest request = HttpUtils.readJson(exchange, RegisterRequest.class);
        Trace.log("CONTROLLER", "AuthController.register() : JSON -> RegisterRequest -> appel du Service");
        Client client = authService.register(request);
        HttpUtils.sendJson(exchange, 201, client);
    }

    public void login(HttpExchange exchange) throws IOException
    {
        LoginRequest request = HttpUtils.readJson(exchange, LoginRequest.class);
        Trace.log("CONTROLLER", "AuthController.login() : JSON -> LoginRequest -> appel du Service");
        String token = authService.login(request);
        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        HttpUtils.sendJson(exchange, 200, response);
    }

    public void logout(HttpExchange exchange) throws IOException
    {
        String token = HttpUtils.readBearerToken(exchange);
        Trace.log("CONTROLLER", "AuthController.logout() -> appel du Service");
        authService.logout(token);
        HttpUtils.sendNoContent(exchange);
    }

    public int requireAuthentication(HttpExchange exchange)
    {
        String token = HttpUtils.readBearerToken(exchange);

        Integer numeroClient = authService.getNumeroClient(token);

        if (numeroClient == null)
        {
            throw new UnauthorizedException("Token invalide");
        }

        Trace.log("AUTH", "Token valide -> client id=" + numeroClient);

        return numeroClient;
    }
}
