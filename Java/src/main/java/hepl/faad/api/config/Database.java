package hepl.faad.api.config;


import java.sql.Connection;
import java.sql.SQLException;

public class Database {
    private final SimpleConnectionPool connectionPool;

    public Database(AppConfig config) throws SQLException
    {
        connectionPool = new SimpleConnectionPool(config);
    }

    public Connection getConnection() throws SQLException
    {
        try
        {
            return connectionPool.getConnection();
        }
        catch (InterruptedException e)
        {
            Thread.currentThread().interrupt();
            throw new SQLException("Attente d'une connexion JDBC interrompue", e);
        }
    }

    public void releaseConnection(Connection conn)
    {
        connectionPool.releaseConnection(conn);
    }

    public void close() {
        connectionPool.close();
    }

}
