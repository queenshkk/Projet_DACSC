package hepl.faad.api.service;

import hepl.faad.api.repository.CaddyRepository;
import hepl.faad.model.entity.CaddyItem;

import java.util.ArrayList;

public class CaddyService {
    private final CaddyRepository repository;

    public CaddyService(CaddyRepository repository)
    {
        this.repository = repository;
    }

    public ArrayList<CaddyItem> rechercher(Integer numeroClient)
    {
        return repository.rechercher(numeroClient);
    }

    public void ajouter(Integer numeroClient, Integer bookId, Integer quantity)
    {
        if (bookId == null || quantity == null || quantity <= 0)
        {
            throw new IllegalArgumentException("Livre ou quantité invalide");
        }

        repository.ajouter(numeroClient, bookId, quantity);
    }

    public void modifierQuantite(Integer numeroClient, Integer bookId, Integer quantity)
    {
        if (bookId == null || quantity == null || quantity <= 0)
        {
            throw new IllegalArgumentException("Livre ou quantité invalide");
        }

        repository.modifierQuantite(numeroClient, bookId, quantity);
    }

    public void supprimer(Integer numeroClient, Integer bookId)
    {
        if (numeroClient == null || bookId == null)
        {
            throw new IllegalArgumentException("Données invalides");
        }

        repository.supprimer(numeroClient, bookId);
    }

    public void vider(Integer numeroClient)
    {
        if (numeroClient == null)
        {
            throw new IllegalArgumentException("Client invalide");
        }

        repository.vider(numeroClient);
    }

    public void acheter(Integer numeroClient)
    {
        repository.acheter(numeroClient);
    }
}
