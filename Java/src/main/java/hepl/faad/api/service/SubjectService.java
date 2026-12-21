package hepl.faad.api.service;

import hepl.faad.api.repository.SubjectRepository;
import hepl.faad.model.entity.Subject;

import java.util.List;

public class SubjectService {
    private final SubjectRepository subjectRepository;

    public SubjectService(SubjectRepository subjectRepository)
    {
        this.subjectRepository = subjectRepository;
    }

    public List<Subject> findAll()
    {
        System.out.println("[SERVICE] SubjectService.findAll() -> appel de SubjectRepository");
        List<Subject> subjects = subjectRepository.findAll();
        System.out.println("[SERVICE] Retour du Repository : " + subjects.size() + " sujet(s)");
        return subjects;
    }
}
