package com.localharvestconnect.repositories;

import com.localharvestconnect.models.PriceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA Repository for PriceHistory entity. Provides historical pricing data for
 * the Deep Netts AI model.
 */
@Repository
public interface PriceHistoryRepository extends JpaRepository<PriceHistory, Long> {

    /**
     * Get recent prices for a specific crop (most recent first) — used by
     * AIPricingEJB
     *
     * @param crop
     * @return
     */
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.cropName = :crop ORDER BY ph.recordedDate DESC")
    List<PriceHistory> findRecentPrices(@Param("crop") String crop);

    /**
     * Get prices for a crop in a specific region
     *
     * @param crop
     * @param region
     * @return
     */
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.cropName = :crop AND ph.region = :region ORDER BY ph.recordedDate DESC")
    List<PriceHistory> findByCropNameAndRegion(@Param("crop") String crop,
            @Param("region") String region);

    /**
     * Get average actual price for a crop (for analytics/reports)
     *
     * @param crop
     * @return
     */
    @Query("SELECT AVG(ph.actualPrice) FROM PriceHistory ph WHERE ph.cropName = :crop")
    Double findAveragePriceByCrop(@Param("crop") String crop);

    /**
     * All price history for a crop category
     *
     * @param category
     * @return
     */
    @Query("SELECT ph FROM PriceHistory ph WHERE ph.category = :category ORDER BY ph.recordedDate DESC")
    List<PriceHistory> findByCategory(@Param("category") String category);
}
