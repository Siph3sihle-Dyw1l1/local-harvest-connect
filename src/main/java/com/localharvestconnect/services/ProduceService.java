package com.localharvestconnect.services;

import com.localharvestconnect.ejbs.AIPricingEJB;
import com.localharvestconnect.ejbs.ProduceEJB;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.ProduceRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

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

    // Upload directory — set to your server's static folder
    private static final String UPLOAD_DIR
            = System.getProperty("user.home") + "/lhc-uploads/";

    public ProduceService(ProduceEJB produceEJB, AIPricingEJB aiPricingEJB,
            ProduceRepository produceRepository) {
        this.produceEJB = produceEJB;
        this.aiPricingEJB = aiPricingEJB;
        this.produceRepository = produceRepository;
    }

    /**
     * Create a new listing with optional photo upload. 1. Save photo to disk,
     * get URL 2. Get AI price suggestion 3. Call ProduceEJB to INSERT into DB
     */
    public Produce createListing(User farmer, String cropName, String category,
            String grade, Integer qty, BigDecimal price,
            MultipartFile photo, String location) throws IOException {
        // Handle photo upload
        String photoUrl = "/static/img/default-produce.jpg";
        if (photo != null && !photo.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + photo.getOriginalFilename();
            File dest = new File(UPLOAD_DIR + filename);
            dest.getParentFile().mkdirs();
            photo.transferTo(dest);
            photoUrl = "/uploads/" + filename;
        }

        // Get AI price suggestion
        BigDecimal aiPrice = aiPricingEJB.suggestPrice(cropName, grade != null ? grade : "B",
                qty != null ? qty : 100, location != null ? location : "");

        return produceEJB.createListing(farmer, cropName, category, grade,
                qty, qty, price, aiPrice, photoUrl, location);
    }

    /**
     * Update an existing listing
     */
    public Produce updateListing(Long id, String cropName, String category,
            String grade, Integer qty, BigDecimal price, MultipartFile photo,
            String location) throws IOException {
        String photoUrl = null;
        if (photo != null && !photo.isEmpty()) {
            String filename = UUID.randomUUID() + "_" + photo.getOriginalFilename();
            File dest = new File(UPLOAD_DIR + filename);
            dest.getParentFile().mkdirs();
            photo.transferTo(dest);
            photoUrl = "/uploads/" + filename;
        }
        return produceEJB.updateListing(id, cropName, category, grade, qty, price, photoUrl, location);
    }

    /**
     * Soft-delete a listing — also removes from marketplace
     */
    public void deleteListing(Long id) {
        produceEJB.deleteListing(id);
    }

    /**
     * Marketplace: all active listings
     */
    public List<Produce> getAllActive() {
        return produceEJB.getAllActive();
    }

    /**
     * Farmer dashboard: own listings
     */
    public List<Produce> getByFarmer(User farmer) {
        return produceEJB.getByFarmer(farmer);
    }

    /**
     * Marketplace: search by keyword
     */
    public List<Produce> search(String keyword) {
        return produceRepository.findByCropNameContaining(keyword);
    }

    /**
     * Marketplace: filter by category
     */
    public List<Produce> filterByCategory(String category) {
        return produceRepository.findByCategory(category);
    }

    /**
     * Marketplace: filter by price range
     */
    public List<Produce> filterByPrice(BigDecimal min, BigDecimal max) {
        return produceRepository.findByPriceRange(min, max);
    }

    /**
     * Get single produce by id
     */
    public Produce findById(Long id) {
        return produceEJB.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produce not found: " + id));
    }
}
