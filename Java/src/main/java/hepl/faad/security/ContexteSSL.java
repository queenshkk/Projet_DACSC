package hepl.faad.security;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.util.Properties;

public class ContexteSSL {
    public static SSLContext creerContexte(String role) throws Exception {
        Properties properties = new Properties();
        FileInputStream input = new FileInputStream("tls/ssl.properties");
        properties.load(input);
        input.close();

        String fichierKeystore = properties.getProperty(role + "_KEYSTORE");
        char[] passwdKeystore = properties.getProperty(role + "_STORE_PASSWORD").toCharArray();
        char[] passwdKey = properties.getProperty(role + "_KEY_PASSWORD").toCharArray();

        KeyStore ks = KeyStore.getInstance("PKCS12");

        FileInputStream fichier = new FileInputStream(fichierKeystore);

        ks.load(fichier, passwdKeystore);
        fichier.close();

        KeyManagerFactory kmf = KeyManagerFactory.getInstance("SunX509");
        kmf.init(ks, passwdKey);
        TrustManagerFactory tmf = TrustManagerFactory.getInstance("SunX509");

        tmf.init(ks);

        SSLContext sslC = SSLContext.getInstance("TLS");

        sslC.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);

        return sslC;
    }
}
