package hepl.faad.server.protocole;

import hepl.faad.model.dao.*;
import hepl.faad.model.entity.Book;
import hepl.faad.model.entity.Caddy;
import hepl.faad.model.entity.CaddyItem;
import hepl.faad.model.entity.Client;
import hepl.faad.model.viewmodel.CaddyItemSearchVM;
import hepl.faad.model.viewmodel.ClientSearchVM;
import hepl.faad.security.DigestBSPPS;
import hepl.faad.security.MyCrypto;
import hepl.faad.server.Logger;
import hepl.faad.server.reponses.*;
import hepl.faad.server.requetes.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;


public class BSPPS implements Protocole{
    private final Logger logger;
    private final ClientDAO clientDAO;
    private final BookDAO bookDAO;
    private final CaddyDAO caddyDAO;
    private final CaddyItemDAO caddyItemDAO;
    private final Map<Socket, SecretKey> clesSession = new HashMap<>();
    private final Map<Socket, byte[]> sels = new HashMap<>();
    private final Map<Socket, ArrayList<Integer>> clientsEnCours = new HashMap<>();
    private final Map<Socket, Integer> clientsAuthentifies = new HashMap<>();

    public BSPPS(Logger logger) {
        this.logger = logger;
        this.clientDAO = new ClientDAO();
        this.bookDAO = new BookDAO();
        this.caddyDAO = new CaddyDAO();
        this.caddyItemDAO = new CaddyItemDAO();
    }

    @Override
    public String getNom() {
        return "BSPPS";
    }

    @Override
    public synchronized Reponse TraiteRequete(Requete requete, Socket socket) throws FinConnexionException {
        if (requete instanceof RequeteLOGIN) {
            return traiterLOGIN((RequeteLOGIN) requete, socket);
        }
        if (requete instanceof RequeteDIGEST) {
            return traiterDIGEST((RequeteDIGEST) requete, socket);
        }
        if (requete instanceof RequeteCLE_SESSION) {
            return traiterCLE_SESSION((RequeteCLE_SESSION) requete, socket);
        }
        if (requete instanceof RequeteSELECT_BOOK) {
            return traiterSELECT_BOOK((RequeteSELECT_BOOK) requete, socket);
        }
        if (requete instanceof RequeteADD_CADDY_ITEM_SECURE) {
            return traiterADD_CADDY_ITEM_SECURE((RequeteADD_CADDY_ITEM_SECURE) requete, socket);
        }
        if (requete instanceof RequeteDEL_CADDY_ITEM_SECURE) {
            return traiterDEL_CADDY_ITEM_SECURE((RequeteDEL_CADDY_ITEM_SECURE) requete, socket);
        }
        if (requete instanceof RequeteCANCEL_CADDY_SECURE) {
            return traiterCANCEL_CADDY_SECURE((RequeteCANCEL_CADDY_SECURE) requete, socket);
        }
        if (requete instanceof RequetePAY_CADDY_SECURE) {
            return traiterPAY_CADDY_SECURE((RequetePAY_CADDY_SECURE) requete, socket);
        }

        ReponseLOGIN reponse = new ReponseLOGIN(false);

        return reponse;
    }

    private Reponse traiterLOGIN(RequeteLOGIN requete, Socket socket) {
        logger.Trace("LOGIN BSPPS reçu");

        clesSession.remove(socket);
        sels.remove(socket);
        clientsEnCours.remove(socket);
        clientsAuthentifies.remove(socket);

        String nom = requete.getLastName();
        String prenom = requete.getFirstName();

        if (nom == null || prenom == null) {
            return new ReponseLOGIN(false);
        }

        ClientSearchVM criteres = new ClientSearchVM();
        criteres.setLastName(nom);
        criteres.setFirstName(prenom);

        ArrayList<Client> clients = clientDAO.load(criteres);
        ArrayList<Integer> numerosClients = new ArrayList<>();
        for (Client client : clients)
        {
            if (client.getLastName().trim().equalsIgnoreCase(nom.trim()) &&
                    client.getFirstName().trim().equalsIgnoreCase(prenom.trim()))
            {
                numerosClients.add(client.getId());

            }
        }

        if (numerosClients.isEmpty())
        {
            return new ReponseLOGIN(false);
        }

        byte[] sel = new byte[16];

        SecureRandom sr = new SecureRandom();
        sr.nextBytes(sel);

        sels.put(socket, sel);
        clientsEnCours.put(socket, numerosClients);

        return new ReponseSEL(sel);
    }


    private ReponseLOGIN traiterDIGEST(RequeteDIGEST requete, Socket socket) {
        logger.Trace("DIGEST BSPPS reçu");

        byte[] sel = sels.remove(socket);
        ArrayList<Integer> numerosClients = clientsEnCours.remove(socket);

        if (sel == null || numerosClients == null || requete.getDigest() == null) {
            return new ReponseLOGIN(false);
        }

        try {
            for (Integer numeroClient : numerosClients)
            {
                byte[] digestLocal = DigestBSPPS.calculerDigest(numeroClient, sel);

                boolean valide = DigestBSPPS.verifierDigest(requete.getDigest(), digestLocal);

                if (valide)
                {
                    clientsAuthentifies.put(socket, numeroClient);
                    logger.Trace("Client authentifié");
                    return new ReponseLOGIN(true);
                }
            }

            logger.Trace("Authentification refusée");

            return new ReponseLOGIN(false);

        } catch (Exception ex) {
            logger.Trace("Erreur digest : " + ex.getMessage());
            return new ReponseLOGIN(false);
        }
    }


    private Reponse traiterCLE_SESSION(RequeteCLE_SESSION requete, Socket socket) {
        logger.Trace("CLE_SESSION BSPPS reçue");

        if (!clientsAuthentifies.containsKey(socket)) {
            return new ReponseCLE_SESSION(false);
        }

        try {
            ObjectInputStream ois = new ObjectInputStream(new FileInputStream("clePriveeServeur.ser"));

            PrivateKey clePrivee = (PrivateKey) ois.readObject();

            byte[] cleDecryptee = MyCrypto.DecryptAsymRSA(clePrivee, requete.getCleSessionCryptee());

            SecretKey cleSession = new SecretKeySpec(cleDecryptee, "AES");

            clesSession.put(socket, cleSession);

            logger.Trace("Clé de session AES reçue");
            return new ReponseCLE_SESSION(true);

        } catch (Exception ex) {
            logger.Trace("Erreur clé de session : " + ex.getMessage());
            return new ReponseCLE_SESSION(false);
        }
    }

    private ReponseSELECT_BOOK traiterSELECT_BOOK(RequeteSELECT_BOOK requete, Socket socket) {
        logger.Trace("SELECT_BOOK BSPPS reçu");

        if (!clientsAuthentifies.containsKey(socket)) {
            return new ReponseSELECT_BOOK(new ArrayList<>());
        }

        ArrayList<Book> livres = bookDAO.load(requete.getCriteres());

        return new ReponseSELECT_BOOK(new ArrayList<>(livres));    }


    private ReponseADD_CADDY_ITEM traiterADD_CADDY_ITEM_SECURE(RequeteADD_CADDY_ITEM_SECURE requete, Socket socket) {
        logger.Trace("ADD_CADDY_ITEM BSPPS reçu");

        Integer clientId = clientsAuthentifies.get(socket);
        SecretKey cleSession = clesSession.get(socket);

        if (clientId == null || cleSession == null) {
            return new ReponseADD_CADDY_ITEM(false);
        }

        try {
            byte[] donnees = MyCrypto.DecryptSymAES(cleSession, requete.getDonneesCryptees(), requete.getIv());

            DataInputStream dis = new DataInputStream(new ByteArrayInputStream(donnees));

            int bookId = dis.readInt();
            int quantite = dis.readInt();

            if (bookId <= 0 || quantite <= 0) {
                return new ReponseADD_CADDY_ITEM(false);
            }

            Connection conn = new ConnectDB().getConn();

            if (conn == null) {
                return new ReponseADD_CADDY_ITEM(false);
            }

            double prix = bookDAO.getPrix(conn, bookId);

            if (!bookDAO.diminuerStock(conn, bookId, quantite)) {
                return new ReponseADD_CADDY_ITEM(false);
            }

            Integer idCaddy = caddyDAO.getCaddyNonPaye(conn, clientId);

            if (idCaddy == null) {
                Caddy caddy = new Caddy(null, clientId, LocalDate.now(), 0.0, false);

                caddyDAO.ajouterCaddy(conn, caddy);
                idCaddy = caddy.getId();
            }

            Integer idItem = caddyItemDAO.getCaddyItemId(conn, idCaddy, bookId);

            if (idItem == null) {
                CaddyItem item = new CaddyItem(null, idCaddy, bookId, quantite);
                caddyItemDAO.ajouterCaddyItem(conn, item);
            } else {
                caddyItemDAO.augmenterQuantite(conn, idItem, quantite);
            }

            caddyDAO.augmenterMontant(conn, idCaddy, prix * quantite);

            logger.Trace("Livre ajouté au panier sécurisé");
            return new ReponseADD_CADDY_ITEM(true);

        } catch (Exception ex) {
            logger.Trace("Erreur ADD_CADDY_ITEM : " + ex.getMessage());
            return new ReponseADD_CADDY_ITEM(false);
        }
    }


    private ReponseDEL_CADDY_ITEM traiterDEL_CADDY_ITEM_SECURE(RequeteDEL_CADDY_ITEM_SECURE requete, Socket socket) {
        logger.Trace("DEL_CADDY_ITEM BSPPS reçu");

        Integer clientId = clientsAuthentifies.get(socket);
        SecretKey cleSession = clesSession.get(socket);

        if (clientId == null || cleSession == null) {
            return new ReponseDEL_CADDY_ITEM(false);
        }

        try {
            byte[] donnees = MyCrypto.DecryptSymAES(cleSession, requete.getDonneesCryptees(), requete.getIv());

            DataInputStream dis = new DataInputStream(new ByteArrayInputStream(donnees));

            int bookId = dis.readInt();
            int quantite = dis.readInt();

            if (bookId <= 0 || quantite <= 0) {
                return new ReponseDEL_CADDY_ITEM(false);
            }

            Connection conn = new ConnectDB().getConn();

            if (conn == null) {
                return new ReponseDEL_CADDY_ITEM(false);
            }

            Integer idCaddy = caddyDAO.getCaddyNonPaye(conn, clientId);

            if (idCaddy == null) {
                return new ReponseDEL_CADDY_ITEM(false);
            }

            Integer idItem = caddyItemDAO.getCaddyItemId(conn, idCaddy, bookId);

            if (idItem == null) {
                return new ReponseDEL_CADDY_ITEM(false);
            }

            int quantitePanier = caddyItemDAO.getQuantite(conn, idItem);

            if (quantite > quantitePanier) {
                return new ReponseDEL_CADDY_ITEM(false);
            }

            double prix = bookDAO.getPrix(conn, bookId);

            if (quantite == quantitePanier) {
                caddyItemDAO.supprimerCaddyItem(conn, idItem);
            } else {
                caddyItemDAO.diminuerQuantite(conn, idItem, quantite);
            }

            bookDAO.augmenterStock(conn, bookId, quantite);
            caddyDAO.diminuerMontant(conn, idCaddy, prix * quantite);

            logger.Trace("Livre retiré du panier sécurisé");
            return new ReponseDEL_CADDY_ITEM(true);

        } catch (Exception ex) {
            logger.Trace("Erreur DEL_CADDY_ITEM : " + ex.getMessage());
            return new ReponseDEL_CADDY_ITEM(false);
        }
    }


    private Reponse traiterCANCEL_CADDY_SECURE(RequeteCANCEL_CADDY_SECURE requete, Socket socket) {
        logger.Trace("CANCEL_CADDY BSPPS reçu");

        Integer clientId = clientsAuthentifies.get(socket);
        SecretKey cleSession = clesSession.get(socket);

        if (clientId == null || cleSession == null) {
            return new ReponseLOGIN(false);
        }

        boolean resultat = false;

        try {
            if (clientId.equals(requete.getClientId())) {

                KeyStore keystore = KeyStore.getInstance("JKS");

                char[] motDePasse = "azertyuiop".toCharArray();

                try (FileInputStream fis = new FileInputStream("KeystoreServeur.jks")) {
                    keystore.load(fis, motDePasse);
                }

                PublicKey clePubliqueClient = keystore.getCertificate("client").getPublicKey();

                if (requete.verifierSignature(clePubliqueClient)) {
                    Connection conn = new ConnectDB().getConn();

                    if (conn != null) {
                        Integer idCaddy = caddyDAO.getCaddyNonPaye(conn, clientId);

                        if (idCaddy != null) {
                            CaddyItemSearchVM criteres = new CaddyItemSearchVM();
                            criteres.setCaddyId(idCaddy);

                            ArrayList<CaddyItem> items = caddyItemDAO.load(criteres);

                            for (CaddyItem item : items) {
                                bookDAO.augmenterStock(conn, item.getBookId(), item.getQuantity());

                                caddyItemDAO.supprimerCaddyItem(conn, item.getId());
                            }

                            caddyDAO.supprimerCaddy(conn, idCaddy);
                            resultat = true;
                        }
                    }
                } else {
                    logger.Trace("Signature client invalide");
                }
            }

        } catch (Exception ex) {
            logger.Trace("Erreur CANCEL_CADDY : " + ex.getMessage());
        }

        try {
            return new ReponseCANCEL_CADDY_SECURE(resultat, cleSession);
        } catch (Exception ex) {
            logger.Trace("Erreur HMAC : " + ex.getMessage());
            return new ReponseLOGIN(false);
        }
    }


    private Reponse traiterPAY_CADDY_SECURE(RequetePAY_CADDY_SECURE requete, Socket socket) {
        logger.Trace("PAY_CADDY BSPPS reçu");

        Integer clientId = clientsAuthentifies.get(socket);
        SecretKey cleSession = clesSession.get(socket);

        if (clientId == null || cleSession == null) {
            return new ReponseLOGIN(false);
        }

        boolean resultat = false;

        try {
            if (clientId.equals(requete.getClientId())) {

                KeyStore keystore = KeyStore.getInstance("JKS");

                char[] motDePasse = "azertyuiop".toCharArray();

                try (FileInputStream fis = new FileInputStream("KeystoreServeur.jks")) {
                    keystore.load(fis, motDePasse);
                }

                PublicKey clePubliqueClient = keystore.getCertificate("client").getPublicKey();

                if (requete.verifierSignature(clePubliqueClient)) {

                    byte[] donnees = MyCrypto.DecryptSymAES(cleSession, requete.getDonneesCryptees(), requete.getIv());

                    DataInputStream dis = new DataInputStream(new ByteArrayInputStream(donnees));

                    String numeroVisa = dis.readUTF();
                    String nomVisa = dis.readUTF();

                    if (!numeroVisa.isEmpty() && !nomVisa.isEmpty()) {
                        Connection conn = new ConnectDB().getConn();

                        if (conn != null) {
                            Integer idCaddy = caddyDAO.getCaddyNonPaye(conn, clientId);

                            if (idCaddy != null)
                            {
                                CaddyItemSearchVM criteres = new CaddyItemSearchVM();
                                criteres.setCaddyId(idCaddy);

                                ArrayList<CaddyItem> items = caddyItemDAO.load(criteres);

                                if (!items.isEmpty())
                                {
                                    caddyDAO.payerCaddy(conn, idCaddy);
                                    resultat = true;
                                }
                                else
                                {
                                    logger.Trace("Paiement refuse : panier vide");
                                }
                            }
                        }
                    }
                } else {
                    logger.Trace("Signature client invalide");
                }
            }

        } catch (Exception ex) {
            logger.Trace("Erreur PAY_CADDY : " + ex.getMessage());
        }

        try {
            return new ReponsePAY_CADDY_SECURE(resultat, cleSession);
        } catch (Exception ex) {
            logger.Trace("Erreur HMAC : " + ex.getMessage());
            return new ReponseLOGIN(false);
        }
    }

    public synchronized void fermerSession(Socket socket)
    {
        clesSession.remove(socket);
        sels.remove(socket);
        clientsEnCours.remove(socket);
        clientsAuthentifies.remove(socket);
    }
}
