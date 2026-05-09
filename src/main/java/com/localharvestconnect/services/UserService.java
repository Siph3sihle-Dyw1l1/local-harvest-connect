package com.localharvestconnect.services;

import com.localharvestconnect.ejbs.UserEJB;
import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * UserService — Orchestration layer between Controllers and UserEJB.
 *
 * Also implements UserDetailsService so Spring Security can load
 * users from the database during login.
 */
@Service
public class UserService implements UserDetailsService {

    private final UserEJB        userEJB;
    private final UserRepository userRepository;

    public UserService(UserEJB userEJB, UserRepository userRepository) {
        this.userEJB        = userEJB;
        this.userRepository = userRepository;
    }

    /**
     * Called by Spring Security during login.
     * Loads user by username and returns a UserDetails object
     * with the user's role as a GrantedAuthority (ROLE_FARMER etc.).
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }

    /** Register a new farmer or buyer */
    public User register(String fullName, String username, String password,
                         User.Role role, String email, String phone,
                         String province, String orgSize) {
        return userEJB.registerUser(fullName, username, password, role, email, phone, province, orgSize);
    }

    public User register(String fullName, String username, String password,
                         User.Role role, String email, String phone,
                         String province, String city, String gpsLocation,
                         String idNumber, String orgSize,
                         String idDocument, String landDeedDocument,
                         String farmRegistrationDocument) {
        return userEJB.registerUser(fullName, username, password, role, email, phone, province,
                city, gpsLocation, idNumber, orgSize,
                idDocument, landDeedDocument, farmRegistrationDocument);
    }

    /** Admin: approve a farmer's identity */
    public User approveFarmer(Long farmerId) {
        return userEJB.verifyFarmer(farmerId);
    }

    /** Admin: deactivate/reject a user */
    public User deactivateUser(Long userId) {
        return userEJB.deactivateUser(userId);
    }

    /** Admin: update farmer details */
    public User updateFarmer(Long id, String name, String email,
                              String phone, String province, String gps) {
        return userEJB.updateUser(id, name, email, phone, province, gps);
    }

    /** Admin: delete farmer */
    public void deleteFarmer(Long id) {
        userEJB.deleteUser(id);
    }

    /** Admin: all pending verifications */
    public List<User> getPendingFarmers() {
        return userEJB.getPendingFarmers();
    }

    /** Admin: count pending (for badge) */
    public long countPending() {
        return userEJB.countPending();
    }

    /** Find user by username */
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Not found: " + username));
    }
}
