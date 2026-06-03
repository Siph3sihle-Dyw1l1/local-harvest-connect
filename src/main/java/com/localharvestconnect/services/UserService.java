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
 * Also implements UserDetailsService so Spring Security can load users from the
 * database during login.
 */
@Service
public class UserService implements UserDetailsService {

    private final UserEJB userEJB;
    private final UserRepository userRepository;

    public UserService(UserEJB userEJB, UserRepository userRepository) {
        this.userEJB = userEJB;
        this.userRepository = userRepository;
    }

    /**
     * Called by Spring Security during login. Loads user by username and
     * returns a UserDetails object with the user's role as a GrantedAuthority
     * (ROLE_FARMER etc.).
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                user.isActive(), // enabled — false blocks login immediately
                true, // accountNonExpired
                true, // credentialsNonExpired
                true, // accountNonLocked
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
    }

    /**
     * Register a new farmer or buyer
     *
     * @param fullName
     * @param username
     * @param password
     * @param role
     * @param email
     * @param phone
     * @param province
     * @param orgSize
     * @param idNumber
     * @return
     */
    public User register(String fullName, String username, String password,
            User.Role role, String email, String phone,
            String province, String orgSize, String idNumber) {
        return userEJB.registerUser(fullName, username, password, role, email, phone, province, orgSize, idNumber);
    }

    public User updateGpsLocation(Long userId, String gpsLocation) {
        return userEJB.updateGpsLocation(userId, gpsLocation);
    }

    /**
     * Admin: approve a farmer's identity
     *
     * @param farmerId
     * @return
     */
    public User approveFarmer(Long farmerId) {
        return userEJB.verifyFarmer(farmerId);
    }

    /**
     * Admin: deactivate/reject a user
     *
     * @param userId
     * @return
     */
    public User deactivateUser(Long userId) {
        return userEJB.deactivateUser(userId);
    }

    public User reactivateUser(Long userId) {
        return userEJB.reactivateUser(userId);
    }

    /**
     * Admin: update farmer details
     *
     * @param id
     * @param name
     * @param email
     * @param phone
     * @param province
     * @param gps
     * @return
     */
    public User updateFarmer(Long id, String name, String email,
            String phone, String province, String gps) {
        return userEJB.updateUser(id, name, email, phone, province, gps);
    }

    /**
     * Admin: delete farmer
     *
     * @param id
     */
    public void deleteFarmer(Long id) {
        userEJB.deleteUser(id);
    }

    /**
     * Admin: all pending verifications
     *
     * @return
     */
    public List<User> getPendingFarmers() {
        return userEJB.getPendingFarmers();
    }

    /**
     * Admin: count pending (for badge)
     *
     * @return
     */
    public long countPending() {
        return userEJB.countPending();
    }

    /**
     * Find user by username
     *
     * @param username
     * @return
     */
    // UserService.java
    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }
}
