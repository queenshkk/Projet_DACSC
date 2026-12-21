package hepl.faad.api.service;

import hepl.faad.api.repository.AuthorRepository;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Author;

import java.util.List;

public class AuthorService {
    private final AuthorRepository authorRepository;

    public AuthorService(AuthorRepository authorRepository)
    {
        this.authorRepository = authorRepository;
    }

    public List<Author> findAll()
    {
        Trace.log("SERVICE", "AuthorService.findAll() -> appel de AuthorRepository");
        List<Author> authors = authorRepository.findAll();
        Trace.log("SERVICE", "Retour du Repository : " + authors.size() + " auteur(s)");
        return authors;
    }
}
