package com.localharvestconnect.repositories;

import com.localharvestconnect.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * JPA Repository for User entity. Extends JpaRepository — gives free CRUD:
 * save(), findById(), findAll(), delete(), count() etc. Custom queries written
 * in JPQL (uses class/field names, not SQL table/column names).
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Used by Spring Security during login
     */
    Optional<User> findByUsername(String username);

    /**
     * Find all users by role (ADMIN / FARMER / BUYER)
     */
    @Query("SELECT u FROM User u WHERE u.role = :role ORDER BY u.registeredDate DESC")
    List<User> findByRole(@Param("role") User.Role role);

    /**
     * Find farmers pending identity verification
     */
    @Query("SELECT u FROM User u WHERE u.role = 'FARMER' AND u.isVerified = false AND u.active = true")
    List<User> findUnverifiedFarmers();

    /**
     * Find all active verified farmers for marketplace display
     */
    @Query("SELECT u FROM User u WHERE u.role = 'FARMER' AND u.isVerified = true AND u.active = true")
    List<User> findVerifiedFarmers();

    /**
     * Search farmers by name (for admin filter)
     */
    @Query("SELECT u FROM User u WHERE u.role = 'FARMER' AND LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> searchFarmersByName(@Param("name") String name);

    /**
     * Count pending verifications (for admin badge)
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'FARMER' AND u.isVerified = false AND u.active = true")
    long countPendingVerifications();

    /**
     * Check if username already exists
     */
    boolean existsByUsername(String username);

    /**
     * Count farmers that have been rejected/deactivated
     */

    @Query("SELECT COUNT(u) FROM User u WHERE u.role = 'FARMER' AND u.active = false")
    long countRejectedFarmers();

    /**
     * Count users by role
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.role = :role")
    long countByRole(@Param("role") User.Role role);
}
