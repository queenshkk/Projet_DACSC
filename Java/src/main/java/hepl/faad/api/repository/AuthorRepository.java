package hepl.faad.api.repository;

import hepl.faad.model.entity.Author;

import java.util.ArrayList;

public interface AuthorRepository {
    ArrayList<Author> rechercher();
}
