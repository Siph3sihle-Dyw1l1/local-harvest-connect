package com.localharvestconnect.repositories;

import com.localharvestconnect.models.Produce;
import com.localharvestconnect.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

/**
 * JPA Repository for Produce entity. Custom JPQL queries mirror the marketplace
 * filter logic from the HTML frontend.
 */
@Repository
public interface ProduceRepository extends JpaRepository<Produce, Long> {

    /**
     * All active listings for marketplace display
     *
     * @return
     */
    @Query("SELECT p FROM Produce p WHERE p.isActive = true AND p.farmer.isVerified = true ORDER BY p.listedDate DESC")
    List<Produce> findAllActive();

    /**
     * Farmer's own listings (active + inactive)
     *
     * @param farmer
     * @return
     */
    @Query("SELECT p FROM Produce p WHERE p.farmer = :farmer ORDER BY p.listedDate DESC")
    List<Produce> findByFarmer(@Param("farmer") User farmer);

    /**
     * Farmer's ACTIVE listings only
     *
     * @param farmer
     * @return
     */
    @Query("SELECT p FROM Produce p WHERE p.farmer = :farmer AND p.isActive = true ORDER BY p.listedDate DESC")
    List<Produce> findActiveByFarmer(@Param("farmer") User farmer);

    /**
     * Marketplace: search by crop name keyword
     *
     * @param keyword
     * @return
     */
    @Query("SELECT p FROM Produce p WHERE p.isActive = true AND p.farmer.isVerified = true AND LOWER(p.cropName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Produce> findByCropNameContaining(@Param("keyword") String keyword);

    /**
     * Marketplace: filter by category
     *
     * @param category
     * @return
     */
    @Query("SELECT p FROM Produce p WHERE p.isActive = true AND p.farmer.isVerified = true AND p.category = :category ORDER BY p.listedDate DESC")
    List<Produce> findByCategory(@Param("category") String category);

    /**
     * Marketplace: filter by GPS region (location contains region string)
     *
     * @param region
     * @return
     */
    @Query("SELECT p FROM Produce p WHERE p.isActive = true AND p.farmer.gpsLocation LIKE :region")
    List<Produce> findByLocation(@Param("region") String region);

    /**
     * Marketplace: filter by price range
     *
     * @param min
     * @param max
     * @return
     */
    @Query("SELECT p FROM Produce p WHERE p.isActive = true AND p.farmer.isVerified = true AND p.pricePerKg BETWEEN :min AND :max ORDER BY p.pricePerKg ASC")
    List<Produce> findByPriceRange(@Param("min") BigDecimal min, @Param("max") BigDecimal max);

    /**
     * Count active listings for a farmer (for dashboard stat card)
     *
     * @param farmer
     * @return
     */
    @Query("SELECT COUNT(p) FROM Produce p WHERE p.farmer = :farmer AND p.isActive = true")
    long countActiveByFarmer(@Param("farmer") User farmer);
}
