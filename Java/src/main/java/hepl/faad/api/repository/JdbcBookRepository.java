package hepl.faad.api.repository;

import hepl.faad.api.db.ConnectionPool;
import hepl.faad.model.entity.Book;
import hepl.faad.model.viewmodel.BookSearchVM;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class JdbcBookRepository implements BookRepository {
    private final ConnectionPool pool;

    public JdbcBookRepository(ConnectionPool pool)
    {
        this.pool = pool;
    }

    @Override
    public ArrayList<Book> rechercher(BookSearchVM criteres)
    {
        ArrayList<Book> livres = new ArrayList<>();
        Connection conn = null;

        try
        {
            conn = pool.emprunter();

            String sql = "SELECT books.* FROM books " +
                    "JOIN authors ON books.author_id = authors.id " +
                    "JOIN subjects ON books.subject_id = subjects.id " +
                    "WHERE 1=1 ";

            if (criteres.getId() != null)
                sql += "AND books.id = ? ";

            if (criteres.getTitle() != null)
                sql += "AND books.title LIKE ? ";

            if (criteres.getAuthorLastName() != null)
                sql += "AND authors.last_name LIKE ? ";

            if (criteres.getAuthorFirstName() != null)
                sql += "AND authors.first_name LIKE ? ";

            if (criteres.getSubjectName() != null)
                sql += "AND subjects.name LIKE ? ";

            if (criteres.getMaxPrice() != null)
                sql += "AND books.price <= ? ";

            try (PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                int param = 1;

                if (criteres.getId() != null)
                    pstmt.setInt(param++, criteres.getId());

                if (criteres.getTitle() != null)
                    pstmt.setString(param++, "%" + criteres.getTitle() + "%");

                if (criteres.getAuthorLastName() != null)
                    pstmt.setString(param++, "%" + criteres.getAuthorLastName() + "%");

                if (criteres.getAuthorFirstName() != null)
                    pstmt.setString(param++, "%" + criteres.getAuthorFirstName() + "%");

                if (criteres.getSubjectName() != null)
                    pstmt.setString(param++, "%" + criteres.getSubjectName() + "%");

                if (criteres.getMaxPrice() != null)
                    pstmt.setDouble(param++, criteres.getMaxPrice());

                try (ResultSet rs = pstmt.executeQuery())
                {
                    while (rs.next())
                    {
                        Book livre = new Book(
                                rs.getInt("author_id"),
                                rs.getInt("subject_id"),
                                rs.getString("title"),
                                rs.getString("isbn"),
                                rs.getInt("page_count"),
                                rs.getInt("stock_quantity"),
                                rs.getDouble("price"),
                                rs.getInt("publish_year")
                        );

                        livre.setId(rs.getInt("id"));
                        livres.add(livre);
                    }
                }
            }

            return livres;
        }
        catch (SQLException | InterruptedException ex)
        {
            throw new RuntimeException("Erreur recherche livres", ex);
        }
        finally
        {
            if (conn != null)
                pool.rendre(conn);
        }
    }

    @Override
    public Book rechercherParId(Integer id)
    {
        BookSearchVM criteres = new BookSearchVM();
        criteres.setId(id);

        ArrayList<Book> livres = rechercher(criteres);

        if (livres.isEmpty())
        {
            return null;
        }

        return livres.get(0);
    }
}
