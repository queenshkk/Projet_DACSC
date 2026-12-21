package hepl.faad.api.controller;

import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.dto.AddCaddyItemRequest;
import hepl.faad.api.dto.UpdateCaddyItemRequest;
import hepl.faad.api.service.AuthService;
import hepl.faad.api.service.CaddyService;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Json;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.CaddyItem;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CaddyController {
    private final CaddyService caddyService;

    public CaddyController(CaddyService caddyService)
    {
        this.caddyService = caddyService;
    }

    public void getAll(HttpExchange exchange, Integer numeroClient) throws IOException
    {
        Trace.log("CONTROLLER", "CaddyController.getAll() -> appel du Service");

        List<CaddyItem> articles = caddyService.findAll(numeroClient);

        HttpUtils.sendJson(exchange, 200, articles);
    }

    public void addCaddy(HttpExchange exchange, Integer numeroClient) throws IOException
    {
        AddCaddyItemRequest request = HttpUtils.readJson(exchange, AddCaddyItemRequest.class);

        Trace.log("CONTROLLER", "CaddyController.addCaddy() -> appel du Service");

        caddyService.addCaddy(numeroClient, request.getBookId(), request.getQuantity());

        HttpUtils.sendNoContent(exchange);
    }

    public void updateQuantity(HttpExchange exchange, Integer numeroClient, Integer bookId) throws IOException
    {
        UpdateCaddyItemRequest request = HttpUtils.readJson(exchange, UpdateCaddyItemRequest.class);

        Trace.log("CONTROLLER", "CaddyController.updateQuantity() -> appel du Service");

        caddyService.updateQuantity(numeroClient, bookId, request.getQuantity());

        HttpUtils.sendNoContent(exchange);
    }

    public void deleteCaddy(HttpExchange exchange, Integer numeroClient, Integer bookId) throws IOException
    {
        Trace.log("CONTROLLER", "CaddyController.deleteCaddy() -> appel du Service");

        caddyService.deleteCaddy(numeroClient, bookId);

        HttpUtils.sendNoContent(exchange);
    }

    public void cleanCaddy(HttpExchange exchange, Integer numeroClient) throws IOException
    {
        Trace.log("CONTROLLER", "CaddyController.cleanCaddy() -> appel du Service");

        caddyService.cleanCaddy(numeroClient);

        HttpUtils.sendNoContent(exchange);
    }

    public void payCaddy(HttpExchange exchange, Integer numeroClient) throws IOException
    {
        Trace.log("CONTROLLER", "CaddyController.payCaddy() -> appel du Service");

        caddyService.payCaddy(numeroClient);

        HttpUtils.sendNoContent(exchange);
    }
}
