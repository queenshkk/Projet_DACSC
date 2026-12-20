package hepl.faad.security;

import hepl.faad.model.viewmodel.BookSearchVM;
import hepl.faad.server.reponses.*;
import hepl.faad.server.requetes.*;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.io.*;
import java.net.Socket;
import java.security.*;

public class TestLoginBSPPS {
    public static void main(String[] args) throws Exception {
        Security.addProvider(new BouncyCastleProvider());

        String nom = "Nguyen";
        String prenom = "Quynh";
        int numeroClient = 3;

        try (Socket socket = new Socket("127.0.0.1", 5002)) {

            ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());

            ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());

            oos.writeObject(new RequeteLOGIN(nom, prenom));

            Reponse premiereReponse = (Reponse) ois.readObject();

            if (!(premiereReponse instanceof ReponseSEL)) {
                System.out.println("Client introuvable");
                return;
            }

            byte[] sel = ((ReponseSEL) premiereReponse).getSel();
            System.out.println("Sel reçu : " + sel.length + " octets");

            byte[] digest = DigestBSPPS.calculerDigest(numeroClient, sel);

            oos.writeObject(new RequeteDIGEST(digest));

            Reponse deuxiemeReponse = (Reponse) ois.readObject();

            if (deuxiemeReponse instanceof ReponseLOGIN) {
                boolean valide = ((ReponseLOGIN) deuxiemeReponse).isValide();

                System.out.println(valide ? "LOGIN réussi !" : "LOGIN refusé !");

                if (!valide) {
                    return;
                }

                KeyGenerator genCles = KeyGenerator.getInstance("AES", "BC");
                genCles.init(128, new SecureRandom());

                SecretKey cleSession = genCles.generateKey();

                System.out.println("Clé de session AES générée");

                ObjectInputStream oisCle = new ObjectInputStream(new FileInputStream("clePubliqueServeur.ser"));

                PublicKey clePubliqueServeur = (PublicKey) oisCle.readObject();
                oisCle.close();

                System.out.println("Clé publique RSA du serveur récupérée");

                byte[] cleSessionCryptee = MyCrypto.CryptAsymRSA(
                        clePubliqueServeur,
                        cleSession.getEncoded()
                );

                System.out.println("Clé AES chiffrée avec RSA : " + cleSessionCryptee.length + " octets");

                oos.writeObject(new RequeteCLE_SESSION(cleSessionCryptee));

                Reponse reponseCle = (Reponse) ois.readObject();

                if (reponseCle instanceof ReponseCLE_SESSION) {
                    boolean acceptee = ((ReponseCLE_SESSION) reponseCle).isValide();

                    System.out.println(acceptee ? "Clé de session AES acceptée !" : "Clé de session AES refusée !");

                    // Test SELECT_BOOK
                    BookSearchVM criteres = new BookSearchVM();
                    criteres.setMaxPrice(100.0);

                    oos.writeObject(new RequeteSELECT_BOOK(criteres));

                    Reponse reponseLivres = (Reponse) ois.readObject();

                    if (reponseLivres instanceof ReponseSELECT_BOOK) {
                        ReponseSELECT_BOOK reponseBooks = (ReponseSELECT_BOOK) reponseLivres;

                        System.out.println("Nombre de livres trouvés : " + reponseBooks.getLivres().size());

                        for (int i = 0; i < reponseBooks.getLivres().size(); i++) {
                            System.out.println(reponseBooks.getLivres().get(i).getTitle());
                        }


                        if (acceptee) {
                            Integer bookId = null;

                            for (int i = 0; i < reponseBooks.getLivres().size(); i++) {
                                if (reponseBooks.getLivres().get(i).getStockQuantity() > 0) {
                                    bookId = reponseBooks.getLivres().get(i).getId();
                                    break;
                                }
                            }

                            if (bookId != null) {
                                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                                DataOutputStream dos = new DataOutputStream(baos);

                                dos.writeInt(bookId);
                                dos.writeInt(1);

                                byte[] iv = new byte[16];
                                new SecureRandom().nextBytes(iv);

                                byte[] donneesCryptees = MyCrypto.CryptSymAES(cleSession, baos.toByteArray(), iv);

                                oos.writeObject(new RequeteADD_CADDY_ITEM_SECURE(donneesCryptees, iv));

                                Reponse reponseAjout = (Reponse) ois.readObject();

                                if (reponseAjout instanceof ReponseADD_CADDY_ITEM) {
                                    System.out.println("Ajout au panier : " + ((ReponseADD_CADDY_ITEM) reponseAjout).isValide());
                                }
                                // Test DEL_CADDY_ITEM sécurisé

                                ByteArrayOutputStream baosDel = new ByteArrayOutputStream();
                                DataOutputStream dosDel = new DataOutputStream(baosDel);

                                dosDel.writeInt(bookId);
                                dosDel.writeInt(1);

                                byte[] ivDel = new byte[16];
                                new SecureRandom().nextBytes(ivDel);

                                byte[] donneesCrypteesDel = MyCrypto.CryptSymAES(cleSession, baosDel.toByteArray(), ivDel);

                                oos.writeObject(new RequeteDEL_CADDY_ITEM_SECURE(donneesCrypteesDel, ivDel));

                                Reponse reponseSuppression = (Reponse) ois.readObject();

                                if (reponseSuppression instanceof ReponseDEL_CADDY_ITEM) {
                                    System.out.println("Retrait du panier : " + ((ReponseDEL_CADDY_ITEM) reponseSuppression).isValide());
                                }

                                KeyStore keystore = KeyStore.getInstance("JKS");

                                char[] motDePasseKeystore = "azertyuiop".toCharArray();

                                try (FileInputStream fis = new FileInputStream("KeystoreClient.jks")) {
                                    keystore.load(fis, motDePasseKeystore);
                                }

                                PrivateKey clePriveeClient = (PrivateKey) keystore.getKey("client", motDePasseKeystore);
                                /*
                                oos.writeObject(new RequeteCANCEL_CADDY_SECURE(numeroClient, clePriveeClient));

                                Reponse reponseAnnulation = (Reponse) ois.readObject();

                                if (reponseAnnulation instanceof ReponseCANCEL_CADDY_SECURE) {
                                    ReponseCANCEL_CADDY_SECURE rep = (ReponseCANCEL_CADDY_SECURE) reponseAnnulation;

                                    System.out.println("Annulation du panier : " + rep.isValide());
                                    System.out.println("HMAC valide : " + rep.verifierHMAC(cleSession));
                                }*/

                                // Test PAY_CADDY sécurisé
                                ByteArrayOutputStream baosPay = new ByteArrayOutputStream();
                                DataOutputStream dosPay = new DataOutputStream(baosPay);

                                dosPay.writeUTF("4111111111111111");
                                dosPay.writeUTF("CLIENT TEST");
                                dosPay.close();

                                byte[] ivPay = new byte[16];
                                new SecureRandom().nextBytes(ivPay);

                                byte[] donneesCrypteesPay = MyCrypto.CryptSymAES(cleSession, baosPay.toByteArray(), ivPay);

                                oos.writeObject(new RequetePAY_CADDY_SECURE(
                                        numeroClient,
                                        donneesCrypteesPay,
                                        ivPay,
                                        clePriveeClient
                                ));

                                Reponse reponsePaiement = (Reponse) ois.readObject();

                                if (reponsePaiement instanceof ReponsePAY_CADDY_SECURE) {
                                    ReponsePAY_CADDY_SECURE repPay = (ReponsePAY_CADDY_SECURE) reponsePaiement;

                                    System.out.println("Paiement du panier : " + repPay.isValide());
                                    System.out.println("HMAC paiement valide : " + repPay.verifierHMAC(cleSession));
                                }

                            } else {
                                System.out.println("Aucun livre disponible en stock");
                            }
                        }

                    }
                }
            }
        }
    }
}
