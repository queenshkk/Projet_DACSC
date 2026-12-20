package hepl.faad.api.repository;

import hepl.faad.api.db.ConnectionPool;
import hepl.faad.model.dao.ClientDAO;
import hepl.faad.model.entity.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcClientRepository implements ClientRepository{
    private final ClientDAO clientDAO;
    private final ConnectionPool pool;
    public JdbcClientRepository(ConnectionPool pool)
    {
        this.pool = pool;
        clientDAO = new ClientDAO();
    }
    @Override
    public Client inscrire(String nom, String prenom)
    {
        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            String sql = "INSERT INTO clients " +
                    "(last_name, first_name, address) " +
                    "VALUES (?, ?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS))
            {
                pstmt.setString(1, nom);
                pstmt.setString(2, prenom);
                pstmt.setString(3, "");

                pstmt.executeUpdate();

                try (ResultSet rs = pstmt.getGeneratedKeys())
                {
                    if (rs.next())
                    {
                        Client client = new Client(null, nom, prenom, "");
                        client.setId(rs.getInt(1));

                        return client;
                    }
                }
            }

            throw new RuntimeException("Identifiant du client introuvable");
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur lors de l'inscription", ex);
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
    public Client rechercherParId(Integer id)
    {
        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            String sql = "SELECT * FROM clients WHERE id = ?";

            try (PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, id);

                try (ResultSet rs = pstmt.executeQuery())
                {
                    if (rs.next())
                    {
                        Client client = new Client(null, rs.getString("last_name"), rs.getString("first_name"), rs.getString("address"));

                        client.setId(rs.getInt("id"));
                        return client;
                    }
                }
            }

            return null;
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur recherche client", ex);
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
