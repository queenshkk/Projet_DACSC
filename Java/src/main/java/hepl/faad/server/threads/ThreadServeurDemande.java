package hepl.faad.server.threads;

import hepl.faad.server.Logger;
import hepl.faad.server.protocole.Protocole;

import java.io.IOException;
import java.net.Socket;
import java.net.SocketTimeoutException;

public class ThreadServeurDemande extends ThreadServeur {
    public ThreadServeurDemande(int port, Protocole protocole, Logger logger) throws IOException {
        super(port, protocole, logger);
    }

    @Override
    public void run() {
        logger.Trace("Démarrage du TH Serveur (Demande)...");

        while (!this.isInterrupted()) {
            try {
                ssocket.setSoTimeout(2000);

                Socket csocket = ssocket.accept();

                logger.Trace("Connexion acceptée, création TH Client");

                Thread th = new ThreadClientBSPPS(protocole, csocket, logger);

                th.start();

            } catch (SocketTimeoutException ex) {
            } catch (IOException ex) {
                logger.Trace("Erreur I/O : " + ex.getMessage());
            }
        }

        logger.Trace("TH Serveur (Demande) interrompu.");

        try {
            ssocket.close();
        } catch (IOException ex) {
            logger.Trace("Erreur I/O");
        }
    }
}