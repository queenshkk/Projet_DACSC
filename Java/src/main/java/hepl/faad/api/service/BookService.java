package hepl.faad.api.service;

import hepl.faad.api.exception.BadRequestException;
import hepl.faad.api.exception.NotFoundException;
import hepl.faad.api.repository.BookRepository;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Book;
import hepl.faad.model.viewmodel.BookSearchVM;

import java.util.List;

public class BookService {
    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository)
    {
        this.bookRepository = bookRepository;
    }

    public List<Book> getAll(BookSearchVM criteres)
    {
        if (criteres != null)
        {
            if (criteres.getId() != null && criteres.getId() <= 0)
            {
                throw new BadRequestException("Identifiant invalide");
            }

            if (criteres.getMaxPrice() != null &&
                    criteres.getMaxPrice() < 0)
            {
                throw new BadRequestException("Prix maximum invalide");
            }
        }

        Trace.log("SERVICE", "BookService.searchBook() -> appel de BookRepository");
        List<Book> books = bookRepository.findAll(criteres);
        Trace.log("SERVICE", "Retour du Repository : " + books.size() + " livre(s)");

        return books;
    }

    public Book findById(Integer id)
    {
        if (id==null || id <= 0) {
            throw new NotFoundException("Livre introuvable : id=" + id);
        }

        Trace.log("SERVICE", "BookService.searchBookById() -> appel de BookRepository");
        Book book = bookRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Livre introuvable : id=" + id));


        Trace.log("SERVICE", "Livre trouvé -> retour au Controller");
        return book;
    }
}
