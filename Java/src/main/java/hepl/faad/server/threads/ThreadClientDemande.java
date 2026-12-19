package hepl.faad.server.threads;

import hepl.faad.server.Logger;
import hepl.faad.server.protocole.Protocole;

import java.io.IOException;
import java.net.Socket;

public class ThreadClientDemande extends ThreadClient {
    public ThreadClientDemande(Protocole protocole, Socket csocket, Logger logger) throws IOException
    {
        super(protocole, csocket, logger);
    }

    @Override
    public void run()
    {
        logger.Trace("TH Client (Demande) démarre...");

        super.run();

        logger.Trace("TH Client (Demande) se termine.");
    }
}
