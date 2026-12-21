package hepl.faad.api.repository;

import hepl.faad.model.entity.Book;
import hepl.faad.model.viewmodel.BookSearchVM;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public interface BookRepository {
    List<Book> findAll(BookSearchVM criteres);
    Optional<Book> findById(int id);
    boolean decreaseStock(int bookId, int quantity);

    void increaseStock(int bookId, int quantity);
}
