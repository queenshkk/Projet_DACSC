package hepl.faad.api.api;

import com.sun.net.httpserver.HttpServer;
import hepl.faad.api.config.AppConfig;
import hepl.faad.api.config.Database;
import hepl.faad.api.controller.*;
import hepl.faad.api.repository.*;
import hepl.faad.api.repository.jdbc.*;
import hepl.faad.api.router.*;
import hepl.faad.api.service.*;
import hepl.faad.api.auth.TokenManager;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.SQLException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiServer {
    private final AppConfig config;

    private HttpServer httpServer;
    private ExecutorService executor;
    private Database database;

    public ApiServer(AppConfig config)
    {
        this.config = config;
    }

    public void start() throws IOException, SQLException
    {
        database = new Database(config);

        BookRepository bookRepository = new JdbcBookRepository(database);
        AuthorRepository authorRepository = new JdbcAuthorRepository(database);
        SubjectRepository subjectRepository = new JdbcSubjectRepository(database);
        ClientRepository clientRepository = new JdbcClientRepository(database);
        CaddyRepository caddyRepository = new JdbcCaddyRepository(database);

        BookService bookService = new BookService(bookRepository);
        AuthorService authorService = new AuthorService(authorRepository);
        SubjectService subjectService = new SubjectService(subjectRepository);
        AuthService authService = new AuthService(clientRepository, new TokenManager());
        CaddyService caddyService = new CaddyService(caddyRepository, bookRepository);

        BookController bookController = new BookController(bookService);
        AuthorController authorController = new AuthorController(authorService);
        SubjectController subjectController = new SubjectController(subjectService);
        AuthController authController = new AuthController(authService);
        CaddyController caddyController = new CaddyController(caddyService);

        BookRouter bookRouter = new BookRouter(bookController);
        AuthorRouter authorRouter = new AuthorRouter(authorController);
        SubjectRouter subjectRouter = new SubjectRouter(subjectController);
        AuthRouter authRouter = new AuthRouter(authController);
        CaddyRouter caddyRouter = new CaddyRouter(caddyController, authController);
        NotFoundRouter notFoundRouter = new NotFoundRouter();

        httpServer = HttpServer.create(new InetSocketAddress(config.getHttpPort()), 0);

        httpServer.createContext("/api/books", bookRouter);
        httpServer.createContext("/api/authors", authorRouter);
        httpServer.createContext("/api/subjects", subjectRouter);
        httpServer.createContext("/api/auth", authRouter);
        httpServer.createContext("/api/cart", caddyRouter);
        httpServer.createContext("/", notFoundRouter);

        executor = Executors.newFixedThreadPool(config.getHttpThreadPoolSize());

        httpServer.setExecutor(executor);
        httpServer.start();

        Runtime.getRuntime().addShutdownHook(new Thread(this::stop));

        System.out.println("============================================================");
        System.out.println("Book API REST");
        System.out.println("============================================================");

        System.out.println("Serveur HTTP : http://localhost:" + config.getHttpPort());
        System.out.println("Pool HTTP : " + config.getHttpThreadPoolSize() + " threads");
        System.out.println("Base MySQL : " + config.getDbUrl());

        System.out.println();

        System.out.println("GET    /api/books");
        System.out.println("GET    /api/books/{id}");
        System.out.println("GET    /api/authors");
        System.out.println("GET    /api/subjects");
        System.out.println("POST   /api/auth/register");
        System.out.println("POST   /api/auth/login");
        System.out.println("POST   /api/auth/logout");
        System.out.println("GET    /api/cart");
        System.out.println("POST   /api/cart/items");
        System.out.println("PUT    /api/cart/items/{bookId}");
        System.out.println("DELETE /api/cart/items/{bookId}");
        System.out.println("DELETE /api/cart");
        System.out.println("POST   /api/cart/purchase");

        System.out.println("============================================================");
    }

    public void stop()
    {
        if (httpServer != null)
        {
            httpServer.stop(1);
        }

        if (executor != null)
        {
            executor.shutdown();
        }

        if (database != null)
        {
            database.close();
        }
    }
}
