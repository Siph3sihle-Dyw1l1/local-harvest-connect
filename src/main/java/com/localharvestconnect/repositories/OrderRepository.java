package com.localharvestconnect.repositories;

import com.localharvestconnect.models.Order;
import com.localharvestconnect.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA Repository for Order entity. Provides both buyer-facing and farmer-facing
 * order queries.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Buyer: all orders placed by a specific buyer
     *
     * @param buyer
     * @return
     */
    @Query("SELECT o FROM Order o WHERE o.buyer = :buyer ORDER BY o.orderDate DESC")
    List<Order> findByBuyer(@Param("buyer") User buyer);

    /**
     * Buyer: orders filtered by status
     *
     * @param buyer
     * @param status
     * @return
     */
    @Query("SELECT o FROM Order o WHERE o.buyer = :buyer AND o.status = :status ORDER BY o.orderDate DESC")
    List<Order> findByBuyerAndStatus(@Param("buyer") User buyer,
            @Param("status") Order.OrderStatus status);

    /**
     * Farmer: all incoming orders for a specific farmer's produce
     *
     * @param farmer
     * @return
     */
    @Query("SELECT o FROM Order o WHERE o.produce.farmer = :farmer ORDER BY o.orderDate DESC")
    List<Order> findByProduceFarmer(@Param("farmer") User farmer);

    /**
     * Farmer: pending orders only (for Orders tab badge)
     *
     * @param farmer
     * @return
     */
    @Query("SELECT o FROM Order o WHERE o.produce.farmer = :farmer AND o.status = 'PENDING' ORDER BY o.orderDate DESC")
    List<Order> findPendingByFarmer(@Param("farmer") User farmer);

    /**
     * Admin: all orders in the system
     *
     * @return
     */
    @Query("SELECT o FROM Order o ORDER BY o.orderDate DESC")
    List<Order> findAllOrders();

    /**
     * Admin: count all orders (for stat card)
     *
     * @return
     */
    @Query("SELECT COUNT(o) FROM Order o")
    long countAllOrders();

    /**
     * Farmer: count pending orders (for badge)
     *
     * @param farmer
     * @return
     */
    @Query("SELECT COUNT(o) FROM Order o WHERE o.produce.farmer = :farmer AND o.status = 'PENDING'")
    long countPendingByFarmer(@Param("farmer") User farmer);

    /**
     * Report 1: Orders within a date range
     *
     * @param from
     * @param to
     * @return
     */
    @Query("SELECT o FROM Order o WHERE o.orderDate BETWEEN :from AND :to ORDER BY o.orderDate DESC")
    List<Order> findByDateRange(@Param("from") java.time.LocalDateTime from,
            @Param("to") java.time.LocalDateTime to);

    /**
     * Report 1: Orders by status within a date range
     *
     * @param status
     * @param from
     * @param to
     * @return
     */
    @Query("SELECT o FROM Order o WHERE o.status = :status AND o.orderDate BETWEEN :from AND :to ORDER BY o.orderDate DESC")
    List<Order> findByStatusAndDateRange(@Param("status") Order.OrderStatus status,
            @Param("from") java.time.LocalDateTime from,
            @Param("to") java.time.LocalDateTime to);

}
