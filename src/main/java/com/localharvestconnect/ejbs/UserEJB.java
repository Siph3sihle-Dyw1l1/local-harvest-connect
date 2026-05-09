package com.localharvestconnect.ejbs;

import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * UserEJB — Enterprise Bean for user-related transactions.
 *
 * In a full Java EE app this would be @Stateless. In Spring Boot
 * we use @Component + @Transactional which gives the same guarantees:
 * all DB operations in a method either fully commit or fully rollback.
 *
 * Handles: registration, role assignment, farmer verification, deactivation.
 */
@Component
@Transactional
public class UserEJB {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserEJB(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Register a new user — INSERT into users table.
     * BCrypt-encodes the password before saving.
     */
    public User registerUser(String fullName, String username, String rawPassword,
                              User.Role role, String email, String phone,
                              String province, String orgSize) {
        return registerUser(fullName, username, rawPassword, role, email, phone, province,
                null, null, null, orgSize, null, null, null);
    }

    public User registerUser(String fullName, String username, String rawPassword,
                             User.Role role, String email, String phone,
                             String province, String city, String gpsLocation,
                             String idNumber, String orgSize,
                             String idDocument, String landDeedDocument,
                             String farmRegistrationDocument) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already taken: " + username);
        }
        if (email != null && !email.isBlank() && userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already taken: " + email);
        }
        if (phone != null && !phone.isBlank() && userRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException("Phone number already taken: " + phone);
        }
        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEmail(email);
        user.setPhone(phone);
        user.setProvince(province);
        user.setCity(city);
        user.setGpsLocation(gpsLocation);
        user.setIdNumber(idNumber);
        user.setIdDocument(idDocument);
        user.setLandDeedDocument(landDeedDocument);
        user.setFarmRegistrationDocument(farmRegistrationDocument);
        user.setOrganisationSize(orgSize);
        // Farmers start unverified; buyers are auto-verified
        user.setVerified(role == User.Role.BUYER);
        return userRepository.save(user);
    }

    /**
     * Admin approves a farmer — UPDATE isVerified = true.
     */
    public User verifyFarmer(Long farmerId) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found: " + farmerId));
        farmer.setVerified(true);
        return userRepository.save(farmer);
    }

    /**
     * Admin rejects/deactivates a user — UPDATE active = false.
     */
    public User deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setActive(false);
        return userRepository.save(user);
    }

    /**
     * Admin updates farmer details — UPDATE user record.
     */
    public User updateUser(Long userId, String fullName, String email,
                           String phone, String province, String gpsLocation) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setProvince(province);
        user.setGpsLocation(gpsLocation);
        return userRepository.save(user);
    }

    /** READ — all unverified farmers for admin verification tab */
    @Transactional(readOnly = true)
    public List<User> getPendingFarmers() {
        return userRepository.findUnverifiedFarmers();
    }

    /** READ — find user by username (used by Spring Security) */
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /** READ — count pending verifications for admin badge */
    @Transactional(readOnly = true)
    public long countPending() {
        return userRepository.countPendingVerifications();
    }

    /** DELETE — hard delete a user record */
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }
}
