package hepl.faad.api.repository.jdbc;

import hepl.faad.api.config.Database;
import hepl.faad.api.repository.ClientRepository;
import hepl.faad.api.util.Trace;
import hepl.faad.model.dao.ClientDAO;
import hepl.faad.model.entity.Client;

import java.sql.*;
import java.util.Optional;

public class JdbcClientRepository implements ClientRepository {
    private final Database database;
    public JdbcClientRepository(Database database)
    {
        this.database = database;
    }
    @Override
    public Client register(String nom, String prenom)
    {
        String sql = "INSERT INTO clients (last_name, first_name, address) VALUES (?, ?, ?)";
        Trace.log("REPOSITORY", "JdbcClientRepository.register() -> emprunt connexion JDBC / INSERT");
        Connection con = null;

        try
        {
            con = database.getConnection();
            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
            {
                ps.setString(1, nom);
                ps.setString(2, prenom);
                ps.setString(3, "");

                int count = ps.executeUpdate();

                if (count != 1)
                {
                    throw new SQLException("Insertion inattendue : " + count + " ligne(s) modifiee(s)");
                }

                try (ResultSet keys = ps.getGeneratedKeys())
                {
                    if (!keys.next())
                    {
                        throw new SQLException("Identifiant généré introuvable");
                    }

                    Client client = new Client(keys.getInt(1), nom, prenom, "");

                    Trace.log("REPOSITORY", "INSERT exécuté -> id géneré=" + client.getId() + " -> retour au Service");

                    return client;
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de l'inscription du client", e);
        }
        finally
        {
            database.releaseConnection(con);
        }
    }

    @Override
    public Optional<Client> findById(Integer id)
    {
        String sql = "SELECT id, last_name, first_name, address FROM clients WHERE id = ?";
        Trace.log("REPOSITORY", "JdbcClientRepository.findById(" + id + ") -> emprunt connexion JDBC / SELECT");
        Connection con = null;

        try
        {
            con = database.getConnection();

            try (PreparedStatement ps = con.prepareStatement(sql))
            {
                ps.setInt(1, id);

                try (ResultSet rs = ps.executeQuery())
                {
                    if (rs.next())
                    {
                        Client client = mapClient(rs);
                        return Optional.of(client);
                    }

                    return Optional.empty();
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de la lecture d'un client", e);
        }
        finally
        {
            database.releaseConnection(con);
        }
    }

    private Client mapClient(ResultSet rs) throws SQLException
    {
        return new Client(
                rs.getInt("id"),
                rs.getString("last_name"),
                rs.getString("first_name"),
                rs.getString("address")
        );
    }
}
