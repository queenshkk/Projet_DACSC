package hepl.faad.api.service;

import hepl.faad.api.exception.BadRequestException;
import hepl.faad.api.exception.NotFoundException;
import hepl.faad.api.repository.BookRepository;
import hepl.faad.api.repository.CaddyRepository;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Book;
import hepl.faad.model.entity.Caddy;
import hepl.faad.model.entity.CaddyItem;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CaddyService {
    private final CaddyRepository caddyRepository;
    private final BookRepository bookRepository;


    public CaddyService(CaddyRepository caddyRepository, BookRepository bookRepository)
    {
        this.caddyRepository = caddyRepository;
        this.bookRepository = bookRepository;
    }

    public List<CaddyItem> findAll(Integer numeroClient)
    {
        validateClient(numeroClient);

        Trace.log("SERVICE", "CaddyService.findAll()");

        Integer caddyId = getCaddyId(numeroClient);

        if (caddyId == null)
        {
            return new ArrayList<>();
        }

        return caddyRepository.findAll(caddyId);
    }

    public void addCaddy(Integer numeroClient, Integer bookId, Integer quantity)
    {
        validateClient(numeroClient);
        validateBookId(bookId);
        validateQuantity(quantity);

        Trace.log("SERVICE", "CaddyService.addCaddy()");

        Book book = findBook(bookId);

        if (quantity > book.getStockQuantity())
        {
            throw new BadRequestException("Stock insuffisant");
        }

        boolean stockSuffisant = bookRepository.decreaseStock(bookId, quantity);

        if (!stockSuffisant)
        {
            throw new BadRequestException("Stock insuffisant");
        }

        Integer caddyId = getCaddyId(numeroClient);

        if (caddyId == null)
        {
            Caddy caddy = new Caddy(null, numeroClient, LocalDate.now(), 0.0, false
            );

            caddyId = caddyRepository.create(caddy);
        }

        CaddyItem item = findItem(caddyId, bookId);

        if (item == null)
        {
            item = new CaddyItem(null, caddyId, bookId, quantity);

            caddyRepository.insertItem(item);
        }
        else
        {
            int nouvelleQuantite = item.getQuantity() + quantity;

            caddyRepository.updateQuantity(item.getId(), nouvelleQuantite);
        }

        updateAmount(caddyId);
    }

    public void updateQuantity(Integer numeroClient, Integer bookId, Integer quantity)
    {
        validateClient(numeroClient);
        validateBookId(bookId);
        validateQuantity(quantity);

        Trace.log("SERVICE", "CaddyService.updateQuantity()");

        Integer caddyId = getCaddyId(numeroClient);

        if (caddyId == null)
        {
            throw new NotFoundException("Panier introuvable");
        }

        CaddyItem item = findItem(caddyId, bookId);

        if (item == null)
        {
            throw new NotFoundException("Livre absent du panier");
        }

        int ancienneQuantite = item.getQuantity();
        int difference = quantity - ancienneQuantite;

        if (difference > 0)
        {
            boolean stockSuffisant = bookRepository.decreaseStock(bookId, difference);

            if (!stockSuffisant)
            {
                throw new BadRequestException("Stock insuffisant");
            }
        }
        else if (difference < 0)
        {
            bookRepository.increaseStock(bookId, -difference);
        }

        caddyRepository.updateQuantity(item.getId(), quantity);

        updateAmount(caddyId);
    }

    public void deleteCaddy(Integer numeroClient, Integer bookId)
    {
        validateClient(numeroClient);
        validateBookId(bookId);

        Trace.log("SERVICE", "CaddyService.deleteCaddy()");

        Integer caddyId = getCaddyId(numeroClient);

        if (caddyId == null)
        {
            throw new NotFoundException("Panier introuvable");
        }

        CaddyItem item = findItem(caddyId, bookId);

        if (item == null)
        {
            throw new NotFoundException("Livre absent du panier");
        }

        bookRepository.increaseStock(bookId, item.getQuantity());

        caddyRepository.deleteItem(item.getId());

        List<CaddyItem> articles = caddyRepository.findAll(caddyId);

        if (articles.isEmpty())
        {
            caddyRepository.deleteCaddy(caddyId);
        }
        else
        {
            updateAmount(caddyId);
        }
    }

    public void cleanCaddy(Integer numeroClient)
    {
        validateClient(numeroClient);

        Trace.log("SERVICE", "CaddyService.cleanCaddy()");

        Integer caddyId = getCaddyId(numeroClient);

        if (caddyId == null)
        {
            return;
        }

        List<CaddyItem> articles = caddyRepository.findAll(caddyId);

        for (CaddyItem article : articles)
        {
            bookRepository.increaseStock(article.getBookId(), article.getQuantity());

            caddyRepository.deleteItem(article.getId());
        }

        caddyRepository.deleteCaddy(caddyId);
    }

    public void payCaddy(Integer numeroClient)
    {
        validateClient(numeroClient);

        Trace.log("SERVICE", "CaddyService.payCaddy()");

        Integer caddyId = getCaddyId(numeroClient);

        if (caddyId == null)
        {
            throw new NotFoundException("Panier introuvable");
        }

        List<CaddyItem> articles = caddyRepository.findAll(caddyId);

        if (articles.isEmpty())
        {
            throw new BadRequestException("Panier vide");
        }

        updateAmount(caddyId);

        caddyRepository.markAsPaid(caddyId);
    }

    private Integer getCaddyId(Integer numeroClient)
    {
        Optional<Integer> panier = caddyRepository.findOpenCaddyId(numeroClient);

        if (panier.isPresent())
        {
            return panier.get();
        }

        return null;
    }

    private CaddyItem findItem(Integer caddyId, Integer bookId)
    {
        List<CaddyItem> articles = caddyRepository.findAll(caddyId);

        for (CaddyItem article : articles)
        {
            if (article.getBookId().equals(bookId))
            {
                return article;
            }
        }

        return null;
    }

    private Book findBook(Integer bookId)
    {
        Optional<Book> book = bookRepository.findById(bookId);

        if (book.isEmpty())
        {
            throw new NotFoundException("Livre introuvable");
        }

        return book.get();
    }

    private void updateAmount(Integer caddyId)
    {
        List<CaddyItem> articles = caddyRepository.findAll(caddyId);

        double montant = 0.0;

        for (CaddyItem article : articles)
        {
            Book book = findBook(article.getBookId());

            double prix = book.getPrice();
            int quantite = article.getQuantity();

            montant = montant + prix * quantite;
        }

        caddyRepository.updateAmount(caddyId, montant);
    }

    private void validateClient(Integer numeroClient)
    {
        if (numeroClient == null || numeroClient <= 0)
        {
            throw new BadRequestException("Numero de client invalide");
        }
    }

    private void validateBookId(Integer bookId)
    {
        if (bookId == null || bookId <= 0)
        {
            throw new BadRequestException("Identifiant du livre invalide");
        }
    }

    private void validateQuantity(Integer quantity)
    {
        if (quantity == null || quantity <= 0)
        {
            throw new BadRequestException("La quantite doit etre strictement positive");
        }
    }
}
