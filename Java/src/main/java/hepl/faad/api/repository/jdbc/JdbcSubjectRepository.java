package hepl.faad.api.repository.jdbc;

import hepl.faad.api.config.Database;
import hepl.faad.api.repository.SubjectRepository;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Subject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcSubjectRepository implements SubjectRepository {
    private final Database database;
    public JdbcSubjectRepository(Database database)
    {
        this.database = database;
    }

    @Override
    public List<Subject> findAll()
    {
        String sql = "SELECT id, name FROM subjects ORDER BY id";

        Trace.log("REPOSITORY", "JdbcSubjectRepository.findAll() -> emprunt connexion JDBC / SELECT");

        Connection con = null;

        try
        {
            con = database.getConnection();

            try (PreparedStatement pstmt = con.prepareStatement(sql); ResultSet rs = pstmt.executeQuery())
            {
                List<Subject> subjects = new ArrayList<>();

                while (rs.next())
                {
                    subjects.add(mapSubject(rs));

                }
                Trace.log("REPOSITORY", "ResultSet -> " + subjects.size() + " entite(s) Subject -> retour au Service");

                return subjects;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de la lecture des sujets", e);
        }
        finally
        {
            database.releaseConnection(con);

        }
    }

    private Subject mapSubject(ResultSet rs) throws SQLException
    {
        return new Subject(
                rs.getInt("id"),
                rs.getString("name")
        );
    }
}
