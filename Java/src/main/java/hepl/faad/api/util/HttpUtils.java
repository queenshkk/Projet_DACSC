package hepl.faad.api.util;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class HttpUtils {
    private HttpUtils()
    {
    }

    public static Map<String, String> parseQuery(String rawQuery)
    {
        Map<String, String> params = new HashMap<>();

        if (rawQuery == null || rawQuery.isBlank())
        {
            return params;
        }

        for (String pair : rawQuery.split("&"))
        {
            String[] parts = pair.split("=", 2);

            String key = urlDecode(parts[0]);
            String value = parts.length == 2 ? urlDecode(parts[1]) : "";

            params.put(key, value);
        }

        return params;
    }

    private static String urlDecode(String value)
    {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }
}
