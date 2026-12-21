package hepl.faad.controller;

import hepl.faad.model.entity.Book;
import hepl.faad.model.viewmodel.BookSearchVM;
import hepl.faad.network.ClientAchatSecureTCP;
import hepl.faad.security.DigestBSPPS;
import hepl.faad.security.MyCrypto;
import hepl.faad.server.reponses.*;
import hepl.faad.server.requetes.*;
import hepl.faad.view.GUI.MainWindowClientAchatSecure;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.security.*;
import java.util.ArrayList;

public class ClientAchatSecureController implements ActionListener {
    private ClientAchatSecureTCP clientAchatTCP;
    private MainWindowClientAchatSecure view;
    private Integer clientId;
    private SecretKey cleSession;

    public ClientAchatSecureController(MainWindowClientAchatSecure view, ClientAchatSecureTCP clientAchatTCP)
    {
        this.view = view;
        this.clientAchatTCP = clientAchatTCP;
        this.clientId = null;
        view.setController(this);
    }

    public boolean identifierClient(String nom, String prenom, int numeroClient) throws Exception
    {
        RequeteLOGIN requete = new RequeteLOGIN(nom, prenom);

        Reponse premiereReponse = clientAchatTCP.Send(requete);

        if (!(premiereReponse instanceof ReponseSEL))
        {
            return false;
        }

        byte[] sel = ((ReponseSEL) premiereReponse).getSel();

        byte[] digest = DigestBSPPS.calculerDigest(numeroClient, sel);

        RequeteDIGEST requeteDigest = new RequeteDIGEST(digest);

        Reponse deuxiemeReponse = clientAchatTCP.Send(requeteDigest);

        if (deuxiemeReponse instanceof ReponseLOGIN)
        {
            boolean valide = ((ReponseLOGIN) deuxiemeReponse).isValide();

            if (valide)
            {
                clientId = numeroClient;
            }

            return valide;
        }

        return false;
    }

    public boolean envoyerCleSession() throws Exception
    {
        Security.addProvider(new BouncyCastleProvider());

        KeyGenerator genCles = KeyGenerator.getInstance("AES", "BC");
        genCles.init(128, new SecureRandom());

        cleSession = genCles.generateKey();

        ObjectInputStream oisCle = new ObjectInputStream(new FileInputStream("clePubliqueServeur.ser"));

        PublicKey clePubliqueServeur = (PublicKey) oisCle.readObject();

        byte[] cleSessionCryptee = MyCrypto.CryptAsymRSA(clePubliqueServeur, cleSession.getEncoded());

        RequeteCLE_SESSION requete = new RequeteCLE_SESSION(cleSessionCryptee);

        ReponseCLE_SESSION reponse = (ReponseCLE_SESSION) clientAchatTCP.Send(requete);

        return reponse.isValide();
    }

    public ArrayList<Book> selectBook(BookSearchVM criteres) throws IOException, ClassNotFoundException
    {
        RequeteSELECT_BOOK requete = new RequeteSELECT_BOOK(criteres);

        ReponseSELECT_BOOK reponse = (ReponseSELECT_BOOK) clientAchatTCP.Send(requete);

        return reponse.getLivres();
    }

    public boolean addBook(Integer bookId, int quantity) throws Exception
    {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        dos.writeInt(bookId);
        dos.writeInt(quantity);

        byte[] vecteurInit = new byte[16];
        SecureRandom sr = new SecureRandom();
        sr.nextBytes(vecteurInit);

        byte[] donneesCryptees = MyCrypto.CryptSymAES(cleSession, baos.toByteArray(), vecteurInit);

        RequeteADD_CADDY_ITEM_SECURE requete = new RequeteADD_CADDY_ITEM_SECURE(donneesCryptees, vecteurInit);

        ReponseADD_CADDY_ITEM reponse = (ReponseADD_CADDY_ITEM) clientAchatTCP.Send(requete);

        return reponse.isValide();
    }

    public boolean deleteBook(Integer bookId, int quantity) throws Exception
    {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        dos.writeInt(bookId);
        dos.writeInt(quantity);

        byte[] vecteurInit= new byte[16];
        SecureRandom sr = new SecureRandom();
        sr.nextBytes(vecteurInit);

        byte[] donneesCryptees = MyCrypto.CryptSymAES(cleSession, baos.toByteArray(), vecteurInit);

        RequeteDEL_CADDY_ITEM_SECURE requete = new RequeteDEL_CADDY_ITEM_SECURE(donneesCryptees, vecteurInit);

        ReponseDEL_CADDY_ITEM reponse = (ReponseDEL_CADDY_ITEM) clientAchatTCP.Send(requete);

        return reponse.isValide();
    }

    public boolean cancelCaddy() throws Exception
    {
        KeyStore keystore = KeyStore.getInstance("JKS");

        char[] motDePasse = "azertyuiop".toCharArray();

        try (FileInputStream fis = new FileInputStream("KeystoreClient.jks"))
        {
            keystore.load(fis, motDePasse);
        }

        PrivateKey clePriveeClient = (PrivateKey) keystore.getKey("client", motDePasse);

        RequeteCANCEL_CADDY_SECURE requete = new RequeteCANCEL_CADDY_SECURE(clientId, clePriveeClient);

        ReponseCANCEL_CADDY_SECURE reponse = (ReponseCANCEL_CADDY_SECURE) clientAchatTCP.Send(requete);

        return reponse.verifierHMAC(cleSession) && reponse.isValide();
    }

    public boolean payCaddy() throws Exception
    {
        KeyStore keystore = KeyStore.getInstance("JKS");

        char[] motDePasse = "azertyuiop".toCharArray();

        try (FileInputStream fis = new FileInputStream("KeystoreClient.jks"))
        {
            keystore.load(fis, motDePasse);
        }

        PrivateKey clePriveeClient = (PrivateKey) keystore.getKey("client", motDePasse);

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);

        dos.writeUTF(view.getVisaNumber());
        dos.writeUTF(view.getVisaName());

        byte[] vecteurInit = new byte[16];
        SecureRandom sr = new SecureRandom();
        sr.nextBytes(vecteurInit);

        byte[] donneesCryptees = MyCrypto.CryptSymAES(cleSession, baos.toByteArray(), vecteurInit);

        RequetePAY_CADDY_SECURE requete = new RequetePAY_CADDY_SECURE(clientId, donneesCryptees, vecteurInit, clePriveeClient);

        ReponsePAY_CADDY_SECURE reponse = (ReponsePAY_CADDY_SECURE) clientAchatTCP.Send(requete);

        return reponse.verifierHMAC(cleSession) && reponse.isValide();
    }

    private void refreshBooks() throws IOException, ClassNotFoundException
    {
        BookSearchVM criteres = new BookSearchVM();

        if (!view.getTitle().trim().isEmpty())
        {
            criteres.setTitle(view.getTitle().trim());
        }

        if (!view.getAuthor().trim().isEmpty())
        {
            criteres.setAuthorLastName(view.getAuthor().trim());
        }

        if (!view.getSubject().trim().isEmpty())
        {
            criteres.setSubjectName(view.getSubject().trim());
        }

        if (!view.getMaxPrice().trim().isEmpty())
        {
            criteres.setMaxPrice(Double.parseDouble(view.getMaxPrice().trim()));
        }

        ArrayList<Book> livres = selectBook(criteres);

        view.afficherLivres(livres);
    }

    @Override
    public void actionPerformed(ActionEvent e)
    {
        if (e.getActionCommand().equals("LOGIN"))
        {
            try
            {
                boolean valide = identifierClient(view.getLastName(), view.getFirstName(), view.getClientNumber());

                if (valide && envoyerCleSession())
                {
                    view.showMessage("Connexion sécurisée réussie !");
                }
                else
                {
                    view.showMessage("Connexion refusée !");
                }
            }
            catch (Exception ex)
            {
                view.showMessage(ex.getMessage());
            }
        }

        if (e.getActionCommand().equals("SEARCH_BOOK"))
        {
            try
            {
                refreshBooks();
            }
            catch (Exception ex)
            {
                view.showMessage(ex.getMessage());
            }
        }
        if (e.getActionCommand().equals("ADD_BOOK"))
        {
            Integer bookId = view.getSelectedBookId();

            if (bookId == null)
            {
                view.showMessage("Sélectionnez un livre !");
                return;
            }

            try
            {
                int quantite = view.getQuantity();

                if (addBook(bookId, quantite))
                {
                    view.addCaddy(bookId, view.getSelectedBookTitle(), quantite, view.getSelectedBookPrice());
                    refreshBooks();
                    view.showMessage("Livre ajouté au panier !");
                }
                else
                {
                    view.showMessage("Ajout impossible !");
                }
            }
            catch (Exception ex)
            {
                view.showMessage(ex.getMessage());
            }
        }

        if (e.getActionCommand().equals("DELETE_BOOK"))
        {
            Integer bookId = view.getSelectedCaddyBookId();

            if (bookId == null)
            {
                view.showMessage("Sélectionnez un livre dans le panier !");
                return;
            }

            int quantite = view.getQuantity();

            if (quantite > view.getSelectedCaddyQuantity())
            {
                view.showMessage("Quantité insuffisante dans le panier !");
                return;
            }

            try
            {
                if (deleteBook(bookId, quantite))
                {
                    view.deleteCaddy(bookId, quantite);
                    refreshBooks();
                    view.showMessage("Livre supprimé du panier !");
                }
                else
                {
                    view.showMessage("Suppression impossible !");
                }
            }
            catch (Exception ex)
            {
                view.showMessage(ex.getMessage());
            }
        }
        if (e.getActionCommand().equals("CANCEL_CADDY"))
        {
            try
            {
                if (cancelCaddy())
                {
                    view.clearCaddy();
                    refreshBooks();
                    view.showMessage("Panier annulé !");
                }
                else
                {
                    view.showMessage("Annulation impossible !");
                }
            }
            catch (Exception ex)
            {
                view.showMessage(ex.getMessage());
            }
        }
        if (e.getActionCommand().equals("PAY_CADDY"))
        {
            try
            {
                if (payCaddy())
                {
                    view.clearCaddy();
                    view.showMessage("Paiement effectué !");
                }
                else
                {
                    view.showMessage("Paiement refusé !");
                }
            }
            catch (Exception ex)
            {
                view.showMessage(ex.getMessage());
            }
        }
    }
}
