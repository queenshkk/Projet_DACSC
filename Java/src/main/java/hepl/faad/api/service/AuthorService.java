package hepl.faad.api.service;

import hepl.faad.api.repository.AuthorRepository;
import hepl.faad.model.entity.Author;

import java.util.ArrayList;

public class AuthorService {
    private final AuthorRepository repository;

    public AuthorService(AuthorRepository repository)
    {
        this.repository = repository;
    }

    public ArrayList<Author> rechercher()
    {
        return repository.rechercher();
    }
}
