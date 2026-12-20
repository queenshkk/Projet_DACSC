package hepl.faad.api.repository;

import hepl.faad.api.db.ConnectionPool;
import hepl.faad.model.entity.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class JdbcSubjectRepository implements SubjectRepository {
    private final ConnectionPool pool;

    public JdbcSubjectRepository(ConnectionPool pool)
    {
        this.pool = pool;
    }

    @Override
    public ArrayList<Subject> rechercher()
    {
        ArrayList<Subject> sujets = new ArrayList<>();
        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            String sql = "SELECT * FROM subjects";

            try (PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery())
            {
                while (rs.next())
                {
                    Subject sujet = new Subject(rs.getInt("id"), rs.getString("name"));
                    sujet.setId(rs.getInt("id"));
                    sujets.add(sujet);
                }
            }

            return sujets;
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur recherche sujets", ex);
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
