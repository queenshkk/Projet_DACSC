package hepl.faad.api.repository;

import hepl.faad.model.entity.Book;
import hepl.faad.model.viewmodel.BookSearchVM;

import java.util.ArrayList;

public interface BookRepository {
    ArrayList<Book> rechercher(BookSearchVM criteres);
    Book rechercherParId(Integer id);
}
