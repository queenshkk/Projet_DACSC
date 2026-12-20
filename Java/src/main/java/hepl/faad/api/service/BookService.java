package hepl.faad.api.service;

import hepl.faad.api.repository.BookRepository;
import hepl.faad.model.entity.Book;
import hepl.faad.model.viewmodel.BookSearchVM;

import java.util.ArrayList;

public class BookService {
    private final BookRepository repository;

    public BookService(BookRepository repository)
    {
        this.repository = repository;
    }

    public ArrayList<Book> rechercher(BookSearchVM criteres)
    {
        return repository.rechercher(criteres);
    }

    public Book rechercherParId(Integer id)
    {
        return repository.rechercherParId(id);
    }
}
