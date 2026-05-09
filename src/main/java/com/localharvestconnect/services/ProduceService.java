package com.localharvestconnect.services;

import com.localharvestconnect.ejbs.AIPricingEJB;
import com.localharvestconnect.ejbs.ProduceEJB;
import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.ProduceRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ProduceService {
    private static final String PRODUCE_UPLOADS_DIR = "produce";

    private final ProduceEJB produceEJB;
    private final AIPricingEJB aiPricingEJB;
    private final ProduceRepository produceRepository;
    private final Path uploadRoot;

    public ProduceService(ProduceEJB produceEJB,
                          AIPricingEJB aiPricingEJB,
                          ProduceRepository produceRepository,
                          @Value("${app.upload.dir:uploads}") String uploadDir) {
        this.produceEJB = produceEJB;
        this.aiPricingEJB = aiPricingEJB;
        this.produceRepository = produceRepository;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public Produce createListing(User farmer, String cropName, String category,
                                 String grade, Integer qty, BigDecimal price,
                                 MultipartFile photo, String location) throws IOException {
        String photoUrl = null;
        if (photo != null && !photo.isEmpty()) {
            Path produceUploadsPath = uploadRoot.resolve(PRODUCE_UPLOADS_DIR);
            Files.createDirectories(produceUploadsPath);

            String originalFilename = photo.getOriginalFilename() != null
                    ? Paths.get(photo.getOriginalFilename()).getFileName().toString()
                    : "listing-photo";
            String filename = UUID.randomUUID() + "_" + originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_");
            Path destination = produceUploadsPath.resolve(filename).normalize();

            if (!destination.startsWith(produceUploadsPath)) {
                throw new IOException("Invalid upload path for listing photo.");
            }

            Files.copy(photo.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            photoUrl = "/uploads/" + PRODUCE_UPLOADS_DIR + "/" + filename;
        }

        BigDecimal aiPrice = aiPricingEJB.suggestPrice(
                cropName,
                grade != null ? grade : "B",
                qty != null ? qty : 100,
                location != null ? location : "");

        return produceEJB.createListing(farmer, cropName, category, grade,
                qty, qty, price, aiPrice, photoUrl, location);
    }

    public Produce updateListing(Long id, String cropName, String category,
                                 Integer qty, BigDecimal price) {
        return produceEJB.updateListing(id, cropName, category, qty, price);
    }

    public void deleteListing(Long id) {
        produceEJB.deleteListing(id);
    }

    public List<Produce> getAllActive() {
        return produceEJB.getAllActive();
    }

    public List<Produce> getByFarmer(User farmer) {
        return produceEJB.getByFarmer(farmer);
    }

    public List<Produce> search(String keyword) {
        return produceRepository.findByCropNameContaining(keyword);
    }

    public List<Produce> filterByCategory(String category) {
        return produceRepository.findByCategory(category);
    }

    public List<Produce> filterByPrice(BigDecimal min, BigDecimal max) {
        return produceRepository.findByPriceRange(min, max);
    }

    public Produce findById(Long id) {
        return produceEJB.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Produce not found: " + id));
    }
}
