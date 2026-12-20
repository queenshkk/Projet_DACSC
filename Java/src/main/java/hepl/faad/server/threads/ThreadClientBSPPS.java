package hepl.faad.server.threads;

import hepl.faad.server.Logger;
import hepl.faad.server.protocole.BSPPS;
import hepl.faad.server.protocole.FinConnexionException;
import hepl.faad.server.protocole.Protocole;
import hepl.faad.server.reponses.Reponse;
import hepl.faad.server.requetes.Requete;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ThreadClientBSPPS extends ThreadClient {
    public ThreadClientBSPPS(Protocole protocole, Socket csocket, Logger logger) throws IOException {
        super(protocole, csocket, logger);
    }

    @Override
    public void run() {
        logger.Trace("TH Client BSPPS démarre...");

        try (Socket socket = csocket) {

            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());

            boolean onContinue = true;

            while (onContinue && !isInterrupted()) {
                try {
                    Requete requete = (Requete) ois.readObject();

                    Reponse reponse = protocole.TraiteRequete(requete, socket);

                    oos.writeObject(reponse);

                } catch (FinConnexionException ex) {
                    logger.Trace("Fin de session demandée.");

                    if (ex.getReponse() != null) {
                        oos.writeObject(ex.getReponse());
                        oos.flush();
                    }

                    onContinue = false;
                } catch (EOFException ex) {
                    logger.Trace("Client déconnecté.");
                    onContinue = false;
                }
            }
        }  catch (IOException ex) {
            if ("Connection reset".equals(ex.getMessage())) {
                logger.Trace("Client déconnecté.");
            } else {
                logger.Trace("Erreur I/O : " + ex.getMessage());
            }
        } catch (ClassNotFoundException ex) {
            logger.Trace("Classe de requête inconnue.");
        } finally {
            if (protocole instanceof BSPPS) {
                ((BSPPS) protocole).fermerSession(csocket);
            }
        }

        logger.Trace("TH Client BSPPS terminé.");
    }
}
