package com.localharvestconnect.ejbs;

import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.ProduceRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * ProduceEJB — Enterprise Bean for produce listing transactions.
 *
 * Manages the full produce lifecycle: create, update stock, soft-delete, and
 * trigger AI price suggestions.
 *
 * @Transactional ensures multi-step operations (e.g. save + trigger AI) are
 * atomic — either both succeed or both rollback.
 */
@Component
@Transactional
public class ProduceEJB {

    private final ProduceRepository produceRepository;

    public ProduceEJB(ProduceRepository produceRepository) {
        this.produceRepository = produceRepository;
    }

    /**
     * Farmer adds a new produce listing — INSERT into produce table.Returns the
     * saved entity (with generated id).
     *
     * @param farmer
     * @param cropName
     * @param category
     * @param photoUrl
     * @param grade
     * @param location
     * @param weightKg
     * @param price
     * @param qty
     * @param aiPrice
     * @return
     */
    public Produce createListing(User farmer, String cropName, String category,
            String grade, Integer weightKg, Integer qty,
            BigDecimal price, BigDecimal aiPrice,
            String photoUrl, String location) {
        Produce p = new Produce();
        p.setFarmer(farmer);
        p.setCropName(cropName);
        p.setCategory(category);
        p.setGrade(grade);
        p.setWeightKg(weightKg);
        p.setQuantityAvailable(qty);
        p.setPricePerKg(price);
        p.setAiSuggestedPrice(aiPrice);
        p.setPhotoUrl(photoUrl);
        p.setLocation(location);
        p.setActive(true);
        return produceRepository.save(p);
    }

    /**
     * Farmer edits a listing — UPDATE produce record.
     *
     * @param produceId
     * @param photoUrl
     * @param category
     * @param cropName
     * @param location
     * @param grade
     * @param qty
     * @param price
     * @return
     */
    public Produce updateListing(Long produceId, String cropName, String category,
            String grade, Integer qty, BigDecimal price,
            String photoUrl, String location) {
        Produce p = produceRepository.findById(produceId)
                .orElseThrow(() -> new IllegalArgumentException("Listing not found: " + produceId));
        p.setCropName(cropName);
        p.setCategory(category);
        p.setGrade(grade);
        p.setQuantityAvailable(qty);
        p.setPricePerKg(price);
        p.setLocation(location);
        if (photoUrl != null && !photoUrl.isBlank()) {
            p.setPhotoUrl(photoUrl);
        }
        return produceRepository.save(p);
    }

    /**
     * Hard-delete a listing — Permanently removes the row from the database.
     * @param produceId
     */
    public void deleteListing(Long produceId) {
        produceRepository.deleteById(produceId);
    }

    /**
     * Decrement stock when an order is placed — called by OrderEJB atomically.
     *
     * @param produceId
     * @param quantitySold
     */
    public void decrementStock(Long produceId, int quantitySold) {
        Produce p = produceRepository.findById(produceId)
                .orElseThrow(() -> new IllegalArgumentException("Listing not found: " + produceId));
        int newQty = p.getQuantityAvailable() - quantitySold;
        if (newQty < 0) {
            throw new IllegalStateException("Insufficient stock for: " + p.getCropName());
        }
        p.setQuantityAvailable(newQty);
        if (newQty == 0) {
            p.setActive(false);
        }
        produceRepository.save(p);
    }

    /**
     * READ — all active listings for marketplace
     *
     * @return
     */
    @Transactional(readOnly = true)
    public List<Produce> getAllActive() {
        return produceRepository.findAllActive();
    }

    /**
     * READ — farmer's own listings
     *
     * @param farmer
     * @return
     */
    @Transactional(readOnly = true)
    public List<Produce> getByFarmer(User farmer) {
        return produceRepository.findByFarmer(farmer);
    }

    /**
     * READ — find single listing by id
     *
     * @param id
     * @return
     */
    @Transactional(readOnly = true)
    public Optional<Produce> findById(Long id) {
        return produceRepository.findById(id);
    }
}
