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
 * In a full Java EE app this would be @Stateless. In Spring Boot we use
 *
 * @Component + @Transactional which gives the same guarantees: all DB
 * operations in a method either fully commit or fully rollback.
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
     * Register a new user — INSERT into users table.BCrypt-encodes the password
     * before saving.
     *
     * @param fullName
     * @param username
     * @param rawPassword
     * @param role
     * @param email
     * @param phone
     * @param province
     * @param orgSize
     * @param idNumber
     * @return
     */
    public User registerUser(String fullName, String username, String rawPassword,
            User.Role role, String email, String phone,
            String province, String orgSize, String idNumber) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already taken: " + username);
        }
        User user = new User();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEmail(email);
        user.setPhone(phone);
        user.setProvince(province);
        // Validate and save SA ID number
        if (idNumber != null && !idNumber.isBlank()) {
            if (!idNumber.matches("\\d{13}")) {
                throw new IllegalArgumentException("ID number must be exactly 13 digits.");
            }
            if (userRepository.existsByIdNumber(idNumber)) {
                User existing = userRepository.findByIdNumber(idNumber)
                        .orElseThrow(() -> new IllegalArgumentException("An account with this ID number already exists."));
                if (!existing.isActive()) {
                    throw new IllegalArgumentException("This ID number has been deactivated and cannot be used to register again.");
                }
                throw new IllegalArgumentException("An account with this ID number already exists.");
            }
            user.setIdNumber(idNumber);
        }
        user.setOrganisationSize(orgSize);
        // Farmers start unverified; buyers are auto-verified
        user.setVerified(role == User.Role.BUYER);
        return userRepository.save(user);
    }

    public User updateGpsLocation(Long userId, String gpsLocation) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setGpsLocation(gpsLocation);
        return userRepository.save(user);
    }

    /**
     * Admin approves a farmer — UPDATE isVerified = true.
     *
     * @param farmerId
     * @return
     */
    public User verifyFarmer(Long farmerId) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found: " + farmerId));
        farmer.setVerified(true);
        return userRepository.save(farmer);
    }

    /**
     * Admin rejects/deactivates a user — UPDATE active = false.
     *
     * @param userId
     * @return
     */
    public User deactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setActive(false);
        return userRepository.save(user);
    }

    public User reactivateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        user.setActive(true);
        user.setVerified(false);
        return userRepository.save(user);
    }

    /**
     * Admin updates farmer details — UPDATE user record.
     *
     * @param userId
     * @param fullName
     * @param email
     * @param phone
     * @param province
     * @param gpsLocation
     * @return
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

    /**
     * READ — all unverified farmers for admin verification tab
     *
     * @return
     */
    @Transactional(readOnly = true)
    public List<User> getPendingFarmers() {
        return userRepository.findUnverifiedFarmers();
    }

    /**
     * READ — find user by username (used by Spring Security)
     *
     * @param username
     * @return
     */
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    /**
     * READ — count pending verifications for admin badge
     *
     * @return
     */
    @Transactional(readOnly = true)
    public long countPending() {
        return userRepository.countPendingVerifications();
    }

    /**
     * DELETE — hard delete a user record
     *
     * @param userId
     */
    public void deleteUser(Long userId) {
        userRepository.deleteById(userId);
    }
}
