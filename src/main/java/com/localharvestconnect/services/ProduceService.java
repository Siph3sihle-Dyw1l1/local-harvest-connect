package com.localharvestconnect.services;

import com.localharvestconnect.ejbs.AIPricingEJB;
import com.localharvestconnect.ejbs.ProduceEJB;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.ProduceRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * ProduceService — Orchestration layer for produce listings. Handles photo
 * upload, calls AIPricingEJB for price suggestion, then delegates to ProduceEJB
 * for the DB transaction.
 */
@Service
public class ProduceService {

    private final ProduceEJB produceEJB;
    private final AIPricingEJB aiPricingEJB;
    private final ProduceRepository produceRepository;
    private final GoogleDriveService googleDriveService;

    public ProduceService(ProduceEJB produceEJB, AIPricingEJB aiPricingEJB,
            ProduceRepository produceRepository, GoogleDriveService googleDriveService) {
        this.produceEJB = produceEJB;
        this.aiPricingEJB = aiPricingEJB;
        this.produceRepository = produceRepository;
        this.googleDriveService = googleDriveService;
    }

    /**
     * Create a new listing with optional photo upload.1.Save photo to disk, get
     * URL 2.Get AI price suggestion 3.Call ProduceEJB to INSERT into DB
     *
     * @param farmer
     * @param cropName
     * @param category
     * @param grade
     * @param weightKg
     * @param qty
     * @param price
     * @param photo
     * @param location
     * @return
     * @throws java.io.IOException
     */
    public Produce createListing(User farmer, String cropName, String category,
            String grade, Integer weightKg, Integer qty, BigDecimal price,
            MultipartFile photo, String location) throws IOException {
        // Handle photo upload
        String photoUrl = "/static/img/default-produce.jpg";
        if (photo != null && !photo.isEmpty()) {
            photoUrl = googleDriveService.uploadImage(photo);
        }

        // Get AI price suggestion
        BigDecimal aiPrice = aiPricingEJB.suggestPrice(
                cropName,
                grade != null ? grade : "B",
                weightKg != null ? weightKg : 100, // ← correct parameter
                location != null ? location : ""
        );

        return produceEJB.createListing(farmer, cropName, category, grade,
                weightKg, qty, price, aiPrice, photoUrl, location);
    }

    /**
     * Update an existing listing
     *
     * @param id
     * @param cropName
     * @param category
     * @param grade
     * @param qty
     * @param price
     * @param photo
     * @param location
     * @return
     * @throws java.io.IOException
     */
    public Produce updateListing(Long id, String cropName, String category,
            String grade, Integer qty, BigDecimal price, MultipartFile photo,
            String location) throws IOException {
        String photoUrl = null;
        if (photo != null && !photo.isEmpty()) {
            photoUrl = googleDriveService.uploadImage(photo);
        }
        return produceEJB.updateListing(id, cropName, category, grade, qty, price, photoUrl, location);
    }

    /**
     * Soft-delete a listing — also removes from marketplace
     *
     * @param id
     */
    public void deleteListing(Long id) {
        produceEJB.deleteListing(id);
    }

    /**
     * Marketplace: all active listings
     *
     * @return
     */
    public List<Produce> getAllActive() {
        return produceEJB.getAllActive();
    }

    /**
     * Farmer dashboard: own listings
     *
     * @param farmer
     * @return
     */
    public List<Produce> getByFarmer(User farmer) {
        return produceEJB.getByFarmer(farmer);
    }

    /**
     * Marketplace: search by keyword
     *
     * @param keyword
     * @return
     */
    public List<Produce> search(String keyword) {
        return produceRepository.findByCropNameContaining(keyword);
    }

    /**
     * Marketplace: filter by category
     *
     * @param category
     * @return
     */
    public List<Produce> filterByCategory(String category) {
        return produceRepository.findByCategory(category);
    }

    /**
     * Marketplace: filter by price range
     *
     * @param min
     * @param max
     * @return
     */
    public List<Produce> filterByPrice(BigDecimal min, BigDecimal max) {
        return produceRepository.findByPriceRange(min, max);
    }

    /**
     * Get single produce by id
     *
     * @param id
     * @return
     */
    public Produce findById(Long id) {
        return produceEJB.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produce not found: " + id));
    }
}
