package hepl.faad.security;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.Security;

public class TestCryptoAES {
    public static void main(String[] args) throws Exception {
        Security.addProvider(new BouncyCastleProvider());

        KeyGenerator genCles = KeyGenerator.getInstance("AES", "BC");
        genCles.init(128, new SecureRandom());

        SecretKey cle = genCles.generateKey();

        byte[] iv = new byte[16];
        new SecureRandom().nextBytes(iv);

        String message = "Bonjour BSPPS";

        byte[] messageCrypte = MyCrypto.CryptSymAES(cle, message.getBytes(StandardCharsets.UTF_8), iv);

        byte[] messageDecrypte = MyCrypto.DecryptSymAES(cle, messageCrypte, iv);

        System.out.println("Message original : " + message);
        System.out.println("Message chiffré : " + messageCrypte.length + " octets");
        System.out.println("Message déchiffré : " + new String(messageDecrypte, StandardCharsets.UTF_8));
    }
}
