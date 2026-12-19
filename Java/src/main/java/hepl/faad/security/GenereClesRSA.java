package hepl.faad.security;

import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.io.FileOutputStream;
import java.io.ObjectOutputStream;
import java.security.*;

public class GenereClesRSA {
    public static void main(String[] args) throws Exception {
        Security.addProvider(new BouncyCastleProvider());

        KeyPairGenerator genCles = KeyPairGenerator.getInstance("RSA", "BC");
        genCles.initialize(2048, new SecureRandom());

        KeyPair deuxCles = genCles.generateKeyPair();

        PublicKey clePublique = deuxCles.getPublic();
        PrivateKey clePrivee = deuxCles.getPrivate();
        System.out.println(" *** Cle publique generee = " + clePublique);

        ObjectOutputStream oos1 = new ObjectOutputStream(new FileOutputStream("clePubliqueClient.ser"));
        oos1.writeObject(clePublique);
        oos1.close();
        System.out.println("Sérialisation de la clé publique dans le fichier clePubliqueServeur.ser");

        ObjectOutputStream oos2 = new ObjectOutputStream(new FileOutputStream("clePriveeClient.ser"));
        oos2.writeObject(clePrivee);
        oos2.close();
        System.out.println("Sérialisation de la clé privée dans le fichier clePriveeServeur.ser");
    }
}
