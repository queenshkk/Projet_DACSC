package hepl.faad.server.threads;

import hepl.faad.server.Logger;
import hepl.faad.server.protocole.Protocole;

import java.io.IOException;
import java.net.ServerSocket;

public abstract class ThreadServeur extends Thread {
    protected int port;
    protected Protocole protocole;
    protected Logger logger;

    protected ServerSocket ssocket;

    public ThreadServeur(int port, Protocole protocole, Logger logger) throws IOException {
        this(new ServerSocket(port), protocole, logger);
    }

    public ThreadServeur(ServerSocket ssocket, Protocole protocole, Logger logger) {
        super("TH Serveur (port=" + ssocket.getLocalPort() + ",protocole=" + protocole.getNom() + ")");

        this.port = ssocket.getLocalPort();
        this.protocole = protocole;
        this.logger = logger;
        this.ssocket = ssocket;
    }
}
