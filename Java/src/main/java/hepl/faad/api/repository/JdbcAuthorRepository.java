package hepl.faad.api.repository;

import hepl.faad.api.db.ConnectionPool;
import hepl.faad.model.entity.Author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class JdbcAuthorRepository implements AuthorRepository{
    private final ConnectionPool pool;

    public JdbcAuthorRepository(ConnectionPool pool)
    {
        this.pool = pool;
    }

    @Override
    public ArrayList<Author> rechercher()
    {
        ArrayList<Author> auteurs = new ArrayList<>();
        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            String sql = "SELECT * FROM authors";

            try (PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery())
            {
                while (rs.next())
                {
                    Author auteur = new Author(rs.getInt("id"), rs.getString("last_name"), rs.getString("first_name"));
                    auteur.setId(rs.getInt("id"));
                    auteurs.add(auteur);
                }
            }

            return auteurs;
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur recherche auteurs", ex);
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
