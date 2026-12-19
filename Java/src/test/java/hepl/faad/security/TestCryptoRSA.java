package hepl.faad.security;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Security;

public class TestCryptoRSA {
    public static void main(String[] args) throws Exception {
        Security.addProvider(new BouncyCastleProvider());

        ObjectInputStream ois1 = new ObjectInputStream(new FileInputStream("clePubliqueServeur.ser"));

        PublicKey clePublique = (PublicKey) ois1.readObject();
        ois1.close();

        ObjectInputStream ois2 = new ObjectInputStream(new FileInputStream("clePriveeServeur.ser"));

        PrivateKey clePrivee = (PrivateKey) ois2.readObject();
        ois2.close();

        String message = "Bonjour BSPPS";

        byte[] messageCrypte = MyCrypto.CryptAsymRSA(clePublique, message.getBytes(StandardCharsets.UTF_8));

        byte[] messageDecrypte = MyCrypto.DecryptAsymRSA(clePrivee, messageCrypte);

        System.out.println("Message original : " + message);
        System.out.println("Message chiffré : " + messageCrypte.length + " octets");
        System.out.println("Message déchiffré : " + new String(messageDecrypte, StandardCharsets.UTF_8));
    }
}
