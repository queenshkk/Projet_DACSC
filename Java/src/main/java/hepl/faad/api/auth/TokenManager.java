package hepl.faad.api.auth;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TokenManager {
    private final Map<String, Integer> tokens = new HashMap<>();

    public synchronized String createToken(int userId)
    {
        String token = UUID.randomUUID().toString();
        tokens.put(token, userId);
        return token;
    }

    public synchronized Integer getUserId(String token)
    {
        return tokens.get(token);
    }

    public synchronized void removeToken(String token)
    {
        tokens.remove(token);
    }

}
