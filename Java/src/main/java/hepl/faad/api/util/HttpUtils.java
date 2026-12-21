package hepl.faad.api.util;

import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.exception.BadRequestException;
import hepl.faad.api.exception.UnauthorizedException;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class HttpUtils {
    private HttpUtils()
    {
    }

    public static <T> T readJson(HttpExchange exchange, Class<T> type) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        if (body.isBlank()) {
            throw new BadRequestException("Corps JSON manquant");
        }

        try {
            T object = Json.GSON.fromJson(body, type);

            if (object == null) {
                throw new BadRequestException("Corps JSON manquant");
            }

            return object;
        } catch (JsonParseException e) {
            throw new BadRequestException("JSON invalide");
        }
    }

    public static void sendJson(HttpExchange exchange, int statusCode, Object body) throws IOException {
        String json = Json.GSON.toJson(body);
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        addCors(exchange);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes); exchange.close();
    }

    public static void sendError(HttpExchange exchange, int statusCode, String message) throws IOException {
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("status", statusCode);
        errorResponse.put("error", message);
        sendJson(exchange, statusCode, errorResponse);
    }

    public static void sendNoContent(HttpExchange exchange) throws IOException {
        addCors(exchange);
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
    }

    public static void sendOptions(HttpExchange exchange) throws IOException {
        addCors(exchange);
        exchange.sendResponseHeaders(204, -1);
        exchange.close();
    }

    private static void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "http://localhost:5173");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    public static String readBearerToken(HttpExchange exchange) {
        String authorization = exchange.getRequestHeaders().getFirst("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new UnauthorizedException("Token manquant");
        }
        String token = authorization.substring("Bearer ".length()).trim();
        if (token.isEmpty()) {
            throw new UnauthorizedException("Token manquant");
        }
        return token;
    }

    public static Map<String, String> parseQuery(String rawQuery) {
        Map<String, String> params = new HashMap<>();

        if (rawQuery == null || rawQuery.isBlank()) {
            return params;
        }

        for (String pair : rawQuery.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = urlDecode(parts[0]);
            String value = parts.length == 2 ? urlDecode(parts[1]) : ""; params.put(key, value);
        }

        return params;
    }

    public static Integer parseOptionalInteger(String value, String name) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return Integer.parseInt(value);
        }
        catch (NumberFormatException e) {
            throw new BadRequestException("Parametre de requete invalide : " + name);
        }
    }

    public static BigDecimal parseOptionalBigDecimal(String value, String name) {
        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return new BigDecimal(value);
        }
        catch (NumberFormatException e) {
            throw new BadRequestException("Parametre de requete invalide : " + name);
        }
    }

    private static String urlDecode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
