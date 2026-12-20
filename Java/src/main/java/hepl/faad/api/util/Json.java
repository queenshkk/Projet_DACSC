package hepl.faad.api.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class Json {
    private Json()
    {
    }

    public static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();
}

