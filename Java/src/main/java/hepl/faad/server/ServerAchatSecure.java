package hepl.faad.server;

import hepl.faad.server.protocole.BSPPS;
import hepl.faad.server.protocole.Protocole;
import hepl.faad.server.threads.ThreadServeurDemande;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.io.FileInputStream;
import java.io.IOException;
import java.security.Security;
import java.util.Properties;

public class ServerAchatSecure {
    public static void main(String[] args) {
        System.out.println("Répertoire de travail : " + System.getProperty("user.dir"));
        System.out.println("Clé privée trouvée : "
                + new java.io.File("clePriveeServeur.ser").exists());
        try {
            Security.addProvider(new BouncyCastleProvider());

            Properties properties = new Properties();

            try (FileInputStream input = new FileInputStream("serveurachat.properties")) {
                properties.load(input);
            }

            int port = Integer.parseInt(properties.getProperty("PORT_PAYMENT_SECURE"));

            Logger logger = new LoggerConsole();
            Protocole protocole = new BSPPS(logger);

            ThreadServeurDemande serveur = new ThreadServeurDemande(port, protocole, logger);

            serveur.start();

            System.out.println("Serveur Achat sécurisé démarré sur le port " + port);

        } catch (IOException | NumberFormatException ex) {
            System.err.println("Erreur serveur : " + ex.getMessage());
        }
    }
}
