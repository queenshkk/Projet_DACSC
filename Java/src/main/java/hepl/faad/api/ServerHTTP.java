package hepl.faad.api;

import com.sun.net.httpserver.HttpServer;
import hepl.faad.api.controller.*;
import hepl.faad.api.db.ConnectionPool;
import hepl.faad.api.repository.*;
import hepl.faad.api.router.ApiRouter;
import hepl.faad.api.service.*;
import hepl.faad.api.util.TokenManager;

import java.io.FileInputStream;
import java.net.InetSocketAddress;
import java.util.Properties;

public class ServerHTTP {
    public static void main(String[] args) throws Exception
    {
        HttpServer serveur = HttpServer.create(new InetSocketAddress(8080), 0);

        Properties properties = new Properties();

        try (FileInputStream input = new FileInputStream("serveurachat.properties"))
        {
            properties.load(input);
        }

        String url = properties.getProperty("DB_URL");
        String utilisateur = properties.getProperty("DB_USER");
        String motDePasse = properties.getProperty("DB_PASSWORD");

        ConnectionPool pool = new ConnectionPool(url, utilisateur, motDePasse, 3);

        JdbcBookRepository bookRepository = new JdbcBookRepository(pool);
        BookService service = new BookService(bookRepository);
        BookController controller = new BookController(service);

        JdbcAuthorRepository authorRepository = new JdbcAuthorRepository(pool);
        AuthorService authorService = new AuthorService(authorRepository);
        AuthorController authorController = new AuthorController(authorService);

        JdbcSubjectRepository subjectRepository = new JdbcSubjectRepository(pool);
        SubjectService subjectService = new SubjectService(subjectRepository);
        SubjectController subjectController = new SubjectController(subjectService);

        JdbcClientRepository clientRepository = new JdbcClientRepository(pool);
        TokenManager tokenManager = new TokenManager();
        AuthService authService = new AuthService(clientRepository, tokenManager);
        AuthController authController = new AuthController(authService);

        JdbcCaddyRepository cartRepository = new JdbcCaddyRepository(pool);
        CaddyService cartService = new CaddyService(cartRepository);
        CaddyController caddyController = new CaddyController(cartService, authService);

        serveur.createContext("/api", new ApiRouter(controller, authorController, subjectController, authController, caddyController));
        serveur.start();

        System.out.println("API REST démarrée sur le port 8080");
    }
}
