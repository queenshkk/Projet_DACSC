package hepl.faad.api.repository;

import hepl.faad.api.db.ConnectionPool;
import hepl.faad.model.dao.BookDAO;
import hepl.faad.model.dao.CaddyDAO;
import hepl.faad.model.dao.CaddyItemDAO;
import hepl.faad.model.entity.Caddy;
import hepl.faad.model.entity.CaddyItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class JdbcCaddyRepository implements CaddyRepository {
    private final CaddyDAO caddyDAO = new CaddyDAO();
    private final CaddyItemDAO caddyItemDAO = new CaddyItemDAO();
    private final BookDAO bookDAO = new BookDAO();
    private final ConnectionPool pool;

    public JdbcCaddyRepository(ConnectionPool pool)
    {
        this.pool = pool;
    }
    @Override
    public ArrayList<CaddyItem> rechercher(Integer numeroClient)
    {
        ArrayList<CaddyItem> articles = new ArrayList<>();
        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            String sql = "SELECT * FROM caddy_items " +
                    "WHERE caddyId = (" +
                    "SELECT id FROM caddies " +
                    "WHERE clientId = ? AND payed = false " +
                    "ORDER BY id DESC LIMIT 1)";

            try (PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, numeroClient);

                try (ResultSet rs = pstmt.executeQuery())
                {
                    while (rs.next())
                    {
                        CaddyItem article = new CaddyItem(
                                rs.getInt("id"),
                                rs.getInt("caddyId"),
                                rs.getInt("bookId"),
                                rs.getInt("quantity")
                        );

                        articles.add(article);
                    }
                }
            }

            return articles;
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur consultation panier", ex);
        }
        finally
        {
            if (conn != null)
            {
                pool.rendre(conn);
            }
        }
    }

    @Override
    public void ajouter(Integer numeroClient, Integer bookId, Integer quantity)
    {
        if (numeroClient == null || bookId == null || quantity == null || quantity <= 0)
        {
            throw new IllegalArgumentException("Données invalides");
        }

        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            String sql = "SELECT stock_quantity FROM books WHERE id = ?";

            int stock;

            try (PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, bookId);

                try (ResultSet rs = pstmt.executeQuery())
                {
                    if (!rs.next())
                    {
                        throw new IllegalArgumentException("Livre introuvable");
                    }

                    stock = rs.getInt("stock_quantity");
                }
            }

            Integer caddyId = caddyDAO.getCaddyNonPaye(conn, numeroClient);

            Integer itemId = null;
            int quantiteActuelle = 0;

            if (caddyId != null)
            {
                itemId = caddyItemDAO.getCaddyItemId(conn, caddyId, bookId);

                if (itemId != null)
                {
                    quantiteActuelle = caddyItemDAO.getQuantite(conn, itemId);
                }
            }

            if (quantity > stock - quantiteActuelle)
            {
                throw new IllegalArgumentException("Stock insuffisant");
            }

            double prix = bookDAO.getPrix(conn, bookId);
            double montant = prix * quantity;

            if (caddyId == null)
            {
                Caddy nouveauPanier = new Caddy(
                        null,
                        numeroClient,
                        LocalDate.now(),
                        0.0,
                        false
                );

                caddyDAO.ajouterCaddy(conn, nouveauPanier);
                caddyId = nouveauPanier.getId();
            }

            if (itemId == null)
            {
                CaddyItem item = new CaddyItem(
                        null,
                        caddyId,
                        bookId,
                        quantity
                );

                caddyItemDAO.ajouterCaddyItem(conn, item);
            }
            else
            {
                caddyItemDAO.augmenterQuantite(conn, itemId, quantity);
            }

            caddyDAO.augmenterMontant(conn, caddyId, montant);
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur lors de l'ajout au panier", ex);
        }
        finally
        {
            if (conn != null)
            {
                pool.rendre(conn);
            }
        }
    }

    @Override
    public void modifierQuantite(Integer numeroClient, Integer bookId, Integer quantity)
    {
        if (numeroClient == null || bookId == null || quantity == null || quantity <= 0)
        {
            throw new IllegalArgumentException("Données invalides");
        }

        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            Integer caddyId = caddyDAO.getCaddyNonPaye(conn, numeroClient);

            if (caddyId == null)
            {
                throw new IllegalArgumentException("Panier introuvable");
            }

            Integer itemId = caddyItemDAO.getCaddyItemId(conn, caddyId, bookId);

            if (itemId == null)
            {
                throw new IllegalArgumentException("Livre absent du panier");
            }

            int ancienneQuantite = caddyItemDAO.getQuantite(conn, itemId);
            int difference = quantity - ancienneQuantite;

            String sql = "SELECT stock_quantity FROM books WHERE id = ?";
            int stock;

            try (PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, bookId);

                try (ResultSet rs = pstmt.executeQuery())
                {
                    if (!rs.next())
                    {
                        throw new IllegalArgumentException("Livre introuvable");
                    }

                    stock = rs.getInt("stock_quantity");
                }
            }

            if (quantity > stock)
            {
                throw new IllegalArgumentException("Stock insuffisant");
            }

            double prix = bookDAO.getPrix(conn, bookId);
            double montant = prix * Math.abs(difference);

            if (difference > 0)
            {
                caddyItemDAO.augmenterQuantite(conn, itemId, difference);
                caddyDAO.augmenterMontant(conn, caddyId, montant);
            }
            else if (difference < 0)
            {
                caddyItemDAO.diminuerQuantite(conn, itemId, -difference);
                caddyDAO.diminuerMontant(conn, caddyId, montant);
            }
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur modification quantité", ex);
        }
        finally
        {
            if (conn != null)
            {
                pool.rendre(conn);
            }
        }
    }

    @Override
    public void supprimer(Integer numeroClient, Integer bookId)
    {
        if (numeroClient == null || bookId == null)
        {
            throw new IllegalArgumentException("Données invalides");
        }

        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            Integer caddyId = caddyDAO.getCaddyNonPaye(conn, numeroClient);

            if (caddyId == null)
            {
                throw new IllegalArgumentException("Panier introuvable");
            }

            Integer itemId = caddyItemDAO.getCaddyItemId(conn, caddyId, bookId);

            if (itemId == null)
            {
                throw new IllegalArgumentException("Livre absent du panier");
            }

            int quantite = caddyItemDAO.getQuantite(conn, itemId);
            double prix = bookDAO.getPrix(conn, bookId);
            double montant = prix * quantite;

            caddyItemDAO.supprimerCaddyItem(conn, itemId);
            caddyDAO.diminuerMontant(conn, caddyId, montant);
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur suppression article", ex);
        }
        finally
        {
            if (conn != null)
            {
                pool.rendre(conn);
            }
        }
    }

    @Override
    public void vider(Integer numeroClient)
    {
        if (numeroClient == null)
        {
            throw new IllegalArgumentException("Client invalide");
        }

        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            Integer caddyId = caddyDAO.getCaddyNonPaye(conn, numeroClient);

            if (caddyId == null)
            {
                return;
            }

            String sql = "DELETE FROM caddy_items WHERE caddyId = ?";

            try (PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, caddyId);
                pstmt.executeUpdate();
            }

            caddyDAO.supprimerCaddy(conn, caddyId);
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur annulation panier", ex);
        }
        finally
        {
            if (conn != null)
            {
                pool.rendre(conn);
            }
        }
    }

    @Override
    public void acheter(Integer numeroClient)
    {
        if (numeroClient == null)
        {
            throw new IllegalArgumentException("Client invalide");
        }

        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            Integer caddyId = caddyDAO.getCaddyNonPaye(conn, numeroClient);

            if (caddyId == null)
            {
                throw new IllegalArgumentException("Aucun panier à acheter");
            }

            ArrayList<CaddyItem> articles = new ArrayList<>();

            String sql = "SELECT * FROM caddy_items WHERE caddyId = ?";

            try (PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, caddyId);

                try (ResultSet rs = pstmt.executeQuery())
                {
                    while (rs.next())
                    {
                        CaddyItem article = new CaddyItem(
                                rs.getInt("id"),
                                rs.getInt("caddyId"),
                                rs.getInt("bookId"),
                                rs.getInt("quantity")
                        );

                        articles.add(article);
                    }
                }
            }

            if (articles.isEmpty())
            {
                throw new IllegalArgumentException("Panier vide");
            }

            for (CaddyItem article : articles)
            {
                boolean stockSuffisant = bookDAO.diminuerStock(
                        conn,
                        article.getBookId(),
                        article.getQuantity()
                );

                if (!stockSuffisant)
                {
                    throw new IllegalArgumentException(
                            "Stock insuffisant pour le livre " + article.getBookId()
                    );
                }
            }

            caddyDAO.payerCaddy(conn, caddyId);
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur lors de l'achat", ex);
        }
        finally
        {
            if (conn != null)
            {
                pool.rendre(conn);
            }
        }
    }
}
