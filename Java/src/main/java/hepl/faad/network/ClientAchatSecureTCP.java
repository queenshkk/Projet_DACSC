package hepl.faad.network;

import hepl.faad.server.reponses.Reponse;
import hepl.faad.server.requetes.Requete;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientAchatSecureTCP {
    private String ip;
    private int port;
    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;

    public ClientAchatSecureTCP(String ip, int port) throws IOException {
        this.ip = ip;
        this.port = port;

        socket = new Socket(ip, port);

        oos = new ObjectOutputStream(socket.getOutputStream());
        ois = new ObjectInputStream(socket.getInputStream());
    }

    public Reponse Send(Requete requete) throws IOException, ClassNotFoundException
    {
        oos.writeObject(requete);

        Reponse reponse = (Reponse) ois.readObject();

        return reponse;
    }

    public void Close() throws IOException
    {
        socket.close();
    }
}

