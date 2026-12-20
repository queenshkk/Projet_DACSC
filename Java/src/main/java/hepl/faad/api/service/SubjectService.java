package hepl.faad.api.service;

import hepl.faad.api.repository.SubjectRepository;
import hepl.faad.model.entity.Subject;

import java.util.ArrayList;

public class SubjectService {
    private final SubjectRepository repository;

    public SubjectService(SubjectRepository repository)
    {
        this.repository = repository;
    }

    public ArrayList<Subject> rechercher()
    {
        return repository.rechercher();
    }
}
