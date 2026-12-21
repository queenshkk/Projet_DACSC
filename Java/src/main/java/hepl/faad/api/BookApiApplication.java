package hepl.faad.api;

import hepl.faad.api.api.ApiServer;
import hepl.faad.api.config.AppConfig;

public class BookApiApplication {
    public static void main(String[] args) throws Exception {
        try {
            AppConfig config = new AppConfig("application.properties");
            ApiServer server = new ApiServer(config);
            server.start();
        }
        catch (Exception e) {
            System.err.println("Impossible de demarrer l'API : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
