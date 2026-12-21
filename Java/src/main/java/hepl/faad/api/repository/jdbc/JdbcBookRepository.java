package hepl.faad.api.repository.jdbc;

import hepl.faad.api.config.Database;
import hepl.faad.api.repository.BookRepository;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Book;
import hepl.faad.model.viewmodel.BookSearchVM;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcBookRepository implements BookRepository {
    private static final String SELECT_WITH_AUTHOR_SUBJECT = """
            SELECT b.id,
                   b.author_id,
                   b.subject_id,
                   b.title,
                   b.isbn,
                   b.page_count,
                   b.stock_quantity,
                   b.price,
                   b.publish_year
            FROM books b
            JOIN authors a ON a.id = b.author_id
            JOIN subjects s ON s.id = b.subject_id
            """;

    private final Database database;

    public JdbcBookRepository(Database database)
    {
        this.database = database;
    }

    @Override
    public List<Book> findAll(BookSearchVM criteres)
    {
        StringBuilder sql = new StringBuilder(SELECT_WITH_AUTHOR_SUBJECT).append(" WHERE 1=1");

        if (criteres != null)
        {
            if (criteres.getId() != null)
            {
                sql.append(" AND b.id = ?");
            }

            if (criteres.getTitle() != null && !criteres.getTitle().isBlank())
            {
                sql.append(" AND LOWER(b.title) LIKE LOWER(?)");
            }

            if (criteres.getAuthorLastName() != null &&
                    !criteres.getAuthorLastName().isBlank())
            {
                sql.append(" AND LOWER(a.last_name) LIKE LOWER(?)");
            }

            if (criteres.getAuthorFirstName() != null &&
                    !criteres.getAuthorFirstName().isBlank())
            {
                sql.append(" AND LOWER(a.first_name) LIKE LOWER(?)");
            }

            if (criteres.getSubjectName() != null &&
                    !criteres.getSubjectName().isBlank())
            {
                sql.append(" AND LOWER(s.name) LIKE LOWER(?)");
            }

            if (criteres.getMaxPrice() != null)
            {
                sql.append(" AND b.price <= ?");
            }
        }

        sql.append(" ORDER BY b.id");

        Trace.log("REPOSITORY", "JdbcBookRepository.findAll() -> emprunt connexion JDBC / SELECT");

        Connection con = null;

        try
        {
            con = database.getConnection();

            try (PreparedStatement ps = con.prepareStatement(sql.toString()))
            {
                int paramIndex = 1;

                if (criteres != null)
                {
                    if (criteres.getId() != null)
                    {
                        ps.setInt(paramIndex++, criteres.getId());
                    }

                    if (criteres.getTitle() != null && !criteres.getTitle().isBlank())
                    {
                        ps.setString(paramIndex++, "%" + criteres.getTitle().trim() + "%");
                    }

                    if (criteres.getAuthorLastName() != null && !criteres.getAuthorLastName().isBlank())
                    {
                        ps.setString(paramIndex++, "%" + criteres.getAuthorLastName().trim() + "%");
                    }

                    if (criteres.getAuthorFirstName() != null && !criteres.getAuthorFirstName().isBlank())
                    {
                        ps.setString(paramIndex++, "%" + criteres.getAuthorFirstName().trim() + "%");
                    }

                    if (criteres.getSubjectName() != null && !criteres.getSubjectName().isBlank())
                    {
                        ps.setString(paramIndex++, "%" + criteres.getSubjectName().trim() + "%");
                    }

                    if (criteres.getMaxPrice() != null)
                    {
                        ps.setDouble(paramIndex++, criteres.getMaxPrice());
                    }
                }

                try (ResultSet rs = ps.executeQuery())
                {
                    List<Book> books = new ArrayList<>();

                    while (rs.next())
                    {
                        books.add(mapBook(rs));
                    }

                    Trace.log("REPOSITORY", "ResultSet -> " + books.size() + " entite(s) Book -> retour au Service");

                    return books;
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de la recherche des livres", e);
        }
        finally
        {
            database.releaseConnection(con);
        }
    }

    @Override
    public Optional<Book> findById(int id)
    {
        String sql = SELECT_WITH_AUTHOR_SUBJECT + " WHERE b.id = ?";

        Trace.log("REPOSITORY", "JdbcBookRepository.findById(" + id + ") -> emprunt connexion JDBC / SELECT");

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
                        Book book = mapBook(rs);

                        Trace.log("REPOSITORY", "ResultSet -> entite Book id=" + book.getId() + " -> retour au Service");

                        return Optional.of(book);
                    }

                    return Optional.empty();
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de la lecture d'un livre", e);
        }
        finally
        {
            database.releaseConnection(con);
        }
    }

    @Override
    public boolean decreaseStock(int bookId, int quantity)
    {
        String sql = "UPDATE books " +
                "SET stock_quantity = stock_quantity - ? " +
                "WHERE id = ? AND stock_quantity >= ?";

        Trace.log("REPOSITORY", "JdbcBookRepository.decreaseStock() -> UPDATE");

        Connection con = null;

        try
        {
            con = database.getConnection();

            try (PreparedStatement ps = con.prepareStatement(sql))
            {
                ps.setInt(1, quantity);
                ps.setInt(2, bookId);
                ps.setInt(3, quantity);

                return ps.executeUpdate() == 1;
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de la diminution du stock", e);
        }
        finally
        {
            database.releaseConnection(con);
        }
    }

    @Override
    public void increaseStock(int bookId, int quantity)
    {
        String sql = "UPDATE books " +
                "SET stock_quantity = stock_quantity + ? " +
                "WHERE id = ?";

        Trace.log("REPOSITORY", "JdbcBookRepository.increaseStock() -> UPDATE");

        Connection con = null;

        try
        {
            con = database.getConnection();

            try (PreparedStatement ps = con.prepareStatement(sql))
            {
                ps.setInt(1, quantity);
                ps.setInt(2, bookId);

                if (ps.executeUpdate() != 1)
                {
                    throw new SQLException("Impossible de remettre le livre en stock");
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de la remise en stock", e);
        }
        finally
        {
            database.releaseConnection(con);
        }
    }
    private Book mapBook(ResultSet rs) throws SQLException
    {
        Book book = new Book(
                rs.getInt("author_id"),
                rs.getInt("subject_id"),
                rs.getString("title"),
                rs.getString("isbn"),
                rs.getInt("page_count"),
                rs.getInt("stock_quantity"),
                rs.getDouble("price"),
                rs.getInt("publish_year")
        );

        book.setId(rs.getInt("id"));

        return book;
    }

}
