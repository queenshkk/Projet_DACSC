package hepl.faad.api.repository;

import hepl.faad.model.entity.Author;

import java.util.List;

public interface AuthorRepository {
    List<Author> findAll();
}
