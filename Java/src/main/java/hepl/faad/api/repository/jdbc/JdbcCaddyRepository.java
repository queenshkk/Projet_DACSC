package hepl.faad.api.repository.jdbc;

import hepl.faad.api.config.Database;
import hepl.faad.api.repository.CaddyRepository;
import hepl.faad.api.util.Trace;
import hepl.faad.model.dao.BookDAO;
import hepl.faad.model.dao.CaddyDAO;
import hepl.faad.model.dao.CaddyItemDAO;
import hepl.faad.model.entity.Caddy;
import hepl.faad.model.entity.CaddyItem;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCaddyRepository implements CaddyRepository {
    private final Database database;
    public JdbcCaddyRepository(Database database)
    {
        this.database = database;
    }

    @Override
    public Optional<Integer> findOpenCaddyId(Integer numeroClient)
    {
        String sql = "SELECT id FROM caddies " +
                "WHERE clientId = ? AND payed = false " +
                "ORDER BY id DESC LIMIT 1";

        Trace.log("REPOSITORY", "JdbcCaddyRepository.findOpenCaddyId() -> SELECT");

        Connection con = null;

        try
        {
            con = database.getConnection();

            try (PreparedStatement ps = con.prepareStatement(sql))
            {
                ps.setInt(1, numeroClient);

                try (ResultSet rs = ps.executeQuery())
                {
                    if (rs.next())
                    {
                        return Optional.of(rs.getInt("id"));
                    }

                    return Optional.empty();
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de la recherche du panier", e);
        }
        finally
        {
            database.releaseConnection(con);
        }
    }

    @Override
    public List<CaddyItem> findAll(Integer caddyId)
    {
        String sql = "SELECT id, caddyId, bookId, quantity " +
                "FROM caddy_items WHERE caddyId = ?";

        Trace.log("REPOSITORY", "JdbcCaddyRepository.findAll() -> SELECT");

        Connection con = null;

        try
        {
            con = database.getConnection();

            try (PreparedStatement ps = con.prepareStatement(sql))
            {
                ps.setInt(1, caddyId);

                try (ResultSet rs = ps.executeQuery())
                {
                    List<CaddyItem> articles = new ArrayList<>();

                    while (rs.next())
                    {
                        articles.add(mapCaddyItem(rs));
                    }

                    return articles;
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de la lecture du panier", e);
        }
        finally
        {
            database.releaseConnection(con);
        }
    }

    @Override
    public Integer create(Caddy caddy)
    {
        String sql = "INSERT INTO caddies " +
                "(clientId, date, amount, payed) " +
                "VALUES (?, ?, ?, ?)";

        Trace.log("REPOSITORY", "JdbcCaddyRepository.create() -> INSERT");

        Connection con = null;

        try
        {
            con = database.getConnection();

            try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
            {
                ps.setInt(1, caddy.getClientId());
                ps.setDate(2, Date.valueOf(caddy.getDate()));
                ps.setDouble(3, caddy.getAmount());
                ps.setBoolean(4, caddy.isPayed());

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys())
                {
                    if (!keys.next())
                    {
                        throw new SQLException("Identifiant genere introuvable");
                    }

                    return keys.getInt(1);
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC lors de la creation du panier", e);
        }
        finally
        {
            database.releaseConnection(con);
        }
    }

    @Override
    public void insertItem(CaddyItem item)
    {
        String sql = "INSERT INTO caddy_items " +
                "(caddyId, bookId, quantity) VALUES (?, ?, ?)";

        Trace.log("REPOSITORY", "JdbcCaddyRepository.insertItem() -> INSERT");

        executeUpdate(
                sql,
                item.getCaddyId(),
                item.getBookId(),
                item.getQuantity()
        );
    }

    @Override
    public void updateQuantity(Integer itemId, int quantity)
    {
        String sql = "UPDATE caddy_items " +
                "SET quantity = ? WHERE id = ?";

        Trace.log("REPOSITORY", "JdbcCaddyRepository.updateQuantity() -> UPDATE");

        executeUpdate(sql, quantity, itemId);
    }

    @Override
    public void updateAmount(Integer caddyId, double amount)
    {
        String sql = "UPDATE caddies " +
                "SET amount = ? WHERE id = ?";

        Trace.log("REPOSITORY", "JdbcCaddyRepository.updateAmount() -> UPDATE");

        executeUpdate(sql, amount, caddyId);
    }

    @Override
    public void deleteItem(Integer itemId)
    {
        String sql = "DELETE FROM caddy_items WHERE id = ?";

        Trace.log("REPOSITORY", "JdbcCaddyRepository.deleteItem() -> DELETE");

        executeUpdate(sql, itemId);
    }

    @Override
    public void deleteCaddy(Integer caddyId)
    {
        String sql = "DELETE FROM caddies " +
                "WHERE id = ? AND payed = false";

        Trace.log("REPOSITORY", "JdbcCaddyRepository.deleteCaddy() -> DELETE");

        executeUpdate(sql, caddyId);
    }

    @Override
    public void markAsPaid(Integer caddyId)
    {
        String sql = "UPDATE caddies SET payed = true " +
                "WHERE id = ? AND payed = false";

        Trace.log("REPOSITORY", "JdbcCaddyRepository.markAsPaid() -> UPDATE");

        executeUpdate(sql, caddyId);
    }

    private void executeUpdate(String sql, Object... params)
    {
        Connection con = null;

        try
        {
            con = database.getConnection();

            try (PreparedStatement ps = con.prepareStatement(sql))
            {
                for (int i = 0; i < params.length; i++)
                {
                    ps.setObject(i + 1, params[i]);
                }

                ps.executeUpdate();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("Erreur JDBC", e);
        }
        finally
        {
            database.releaseConnection(con);
        }
    }

    private CaddyItem mapCaddyItem(ResultSet rs) throws SQLException
    {
        return new CaddyItem(
                rs.getInt("id"),
                rs.getInt("caddyId"),
                rs.getInt("bookId"),
                rs.getInt("quantity")
        );
    }
}
