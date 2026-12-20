package hepl.faad.api.util;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TokenManager {
    private final Map<String, Integer> sessions = new HashMap<>();

    public String creerToken(Integer numeroClient)
    {
        String token = UUID.randomUUID().toString();

        sessions.put(token, numeroClient);

        return token;
    }

    public Integer verifierToken(String token)
    {
        return sessions.get(token);
    }

    public void supprimerToken(String token)
    {
        sessions.remove(token);
    }
}
