package hepl.faad.api.repository;

import hepl.faad.model.entity.Subject;

import java.util.List;

public interface SubjectRepository {
    List<Subject> findAll();
}
