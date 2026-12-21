package hepl.faad.api.repository;

import hepl.faad.model.entity.Client;

import java.util.Optional;

public interface ClientRepository {
    Client register(String nom, String prenom);
    Optional<Client> findById(Integer id);
}
