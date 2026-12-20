package hepl.faad.api.repository;

import hepl.faad.model.entity.CaddyItem;

import java.util.ArrayList;

public interface CaddyRepository {
    ArrayList<CaddyItem> rechercher(Integer numeroClient);
    void ajouter(Integer numeroClient, Integer bookId, Integer quantity);
    void modifierQuantite(Integer numeroClient, Integer bookId, Integer quantity);
    void supprimer(Integer numeroClient, Integer bookId);
    void vider(Integer numeroClient);
    void acheter(Integer numeroClient);
}
