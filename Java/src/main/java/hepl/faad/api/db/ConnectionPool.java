package hepl.faad.api.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;

public class ConnectionPool {
    private final ArrayList<Connection> connexions = new ArrayList<>();

    public ConnectionPool(String url, String utilisateur, String motDePasse, int taille) throws SQLException
    {
        for (int i = 0; i < taille; i++)
        {
            connexions.add(DriverManager.getConnection(url, utilisateur, motDePasse));
        }
    }

    public synchronized Connection emprunter() throws InterruptedException
    {
        while (connexions.isEmpty())
        {
            wait();
        }

        return connexions.remove(0);
    }

    public synchronized void rendre(Connection connexion)
    {
        connexions.add(connexion);
        notifyAll();
    }
}
