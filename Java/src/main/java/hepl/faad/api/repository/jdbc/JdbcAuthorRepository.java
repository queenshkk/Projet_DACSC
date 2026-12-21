package hepl.faad.api.repository.jdbc;

import hepl.faad.api.config.Database;
import hepl.faad.api.repository.AuthorRepository;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Author;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcAuthorRepository implements AuthorRepository {
    private final Database database;
    public JdbcAuthorRepository(Database database)
    {
        this.database = database;
    }

    @Override
    public List<Author> findAll()
    {
        String sql = "SELECT id, last_name, first_name FROM authors ORDER BY id";
        Trace.log("REPOSITORY", "JdbcAuthorRepository.findAll() -> emprunt connexion JDBC / SELECT");

        Connection con = null;

        try
        {
            con = database.getConnection();

            try (PreparedStatement pstmt = con.prepareStatement(sql); ResultSet rs = pstmt.executeQuery())
            {
                List<Author> authors = new ArrayList<>();

                while (rs.next())
                {
                    authors.add(mapAuthor(rs));
                }
                Trace.log("REPOSITORY", "ResultSet -> " + authors.size() + " entite(s) Author -> retour au Service");
                return authors;

            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de la lecture des auteurs", e);
        }
        finally
        {
            database.releaseConnection(con);

        }
    }

    private Author mapAuthor(ResultSet rs) throws SQLException
    {
        return new Author(
                rs.getInt("id"),
                rs.getString("last_name"),
                rs.getString("first_name")
        );
    }
}
