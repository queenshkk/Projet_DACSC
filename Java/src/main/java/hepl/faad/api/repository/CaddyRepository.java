package hepl.faad.api.repository;

import hepl.faad.model.entity.Caddy;
import hepl.faad.model.entity.CaddyItem;

import java.util.List;
import java.util.Optional;

public interface CaddyRepository {
    Optional<Integer> findOpenCaddyId(Integer numeroClient);
    List<CaddyItem> findAll(Integer numeroClient);
    Integer create(Caddy caddy);

    void insertItem(CaddyItem item);

    void updateQuantity(Integer itemId, int quantity);

    void updateAmount(Integer caddyId, double amount);

    void deleteItem(Integer itemId);

    void deleteCaddy(Integer caddyId);

    void markAsPaid(Integer caddyId);
}
