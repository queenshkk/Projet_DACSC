package hepl.faad.api.repository;

import hepl.faad.model.entity.Client;

public interface ClientRepository {
    Client inscrire(String nom, String prenom);
    Client rechercherParId(Integer id);
}
