package com.localharvestconnect.controllers;

import com.localharvestconnect.models.User;
import com.localharvestconnect.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * SetupController — First-run setup page.
 *
 * When the database has no users at all, the app redirects to /setup so the
 * administrator can create the first admin account. Once any user exists,
 * /setup is permanently disabled.
 *
 * Assessment 4: "New users can be created dynamically" — this covers the
 * initial admin account creation without hardcoded data.
 */
@Controller
@RequestMapping("/setup")
public class SetupController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public SetupController(UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * GET /setup
     *
     * @param model
     * @return
     */
    @GetMapping
    public String setupPage(Model model) {
        // Disable setup if any user already exists
        if (userRepository.count() > 0) {
            return "redirect:/login";
        }
        model.addAttribute("setupMode", true);
        return "setup";
    }

    /**
     * POST /setup
     *
     * @param fullName
     * @param username
     * @param password
     * @param confirmPassword
     * @param email
     * @param redirect
     * @return
     */
    @PostMapping
    public String createFirstAdmin(
            @RequestParam String fullName,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam(required = false) String email,
            RedirectAttributes redirect) {

        try {
            // Disable if already set up
            if (userRepository.count() > 0) {
                redirect.addFlashAttribute("errorMsg",
                        "Setup has already been completed. Please log in.");
                return "redirect:/login";
            }

            // Validation
            if (fullName == null || fullName.isBlank()) {
                throw new IllegalArgumentException("Full name is required.");
            }
            if (username == null || username.length() < 3) {
                throw new IllegalArgumentException("Username must be at least 3 characters.");
            }
            if (password == null || password.length() < 6) {
                throw new IllegalArgumentException("Password must be at least 6 characters.");
            }
            if (confirmPassword == null || !password.equals(confirmPassword)) {
                throw new IllegalArgumentException("Passwords do not match.");
            }

            // Create the first admin account
            User admin = new User(fullName, username,
                    passwordEncoder.encode(password), User.Role.ADMIN);
            admin.setVerified(true);
            admin.setActive(true);
            admin.setEmail(email);
            userRepository.save(admin);

            redirect.addFlashAttribute("successMsg",
                    "Admin account created successfully! You can now sign in.");
            return "redirect:/login";
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("errorMsg", "Setup failed: " + e.getMessage());
            return "redirect:/setup";
        }
    }
}
