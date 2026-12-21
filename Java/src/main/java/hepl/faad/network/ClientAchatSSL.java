package hepl.faad.network;

import hepl.faad.security.ContexteSSL;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.IOException;
import java.net.Socket;

public class ClientAchatSSL extends ClientAchatTCP {
    private SSLContext sslC;

    public ClientAchatSSL(String ip, int port) throws Exception {
        super(ip, port);
        sslC = ContexteSSL.creerContexte("CLIENT");
    }

    @Override
    protected Socket CreateSocket() throws IOException {
        SSLSocketFactory sslSFac = sslC.getSocketFactory();
        SSLSocket sslSocket = (SSLSocket) sslSFac.createSocket(ip, port);

        try {
            sslSocket.startHandshake();
            return sslSocket;
        }
        catch (IOException ex) {
            sslSocket.close();
            throw ex;
        }
    }
}
