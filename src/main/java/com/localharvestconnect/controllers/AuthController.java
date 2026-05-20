package com.localharvestconnect.controllers;

import com.localharvestconnect.models.User;
import com.localharvestconnect.services.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String landingPage() {
        return "index";
    }

    /**
     * GET /login
     */
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {
        if (error != null) {
            model.addAttribute("errorMsg",
                    "Invalid username or password. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("successMsg",
                    "You have been signed out successfully.");
        }
        return "login";
    }

    /**
     * GET /register
     */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /**
     * POST /register
     */
    @PostMapping("/register")
    public String register(
            @RequestParam String fullName,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) String province,
            @RequestParam(required = false) String organisationSize,
            @RequestParam(required = false) String gpsLocation,
            @RequestParam String role,
            RedirectAttributes redirect,
            Model model) {

        try {
            User.Role userRole = User.Role.valueOf(role.toUpperCase());
            userService.register(fullName, username, password, userRole, email, phone, province, organisationSize);

            // After registering, save gpsLocation if provided (Safe update to prevent breaking existing EJB signature)
            if (gpsLocation != null && !gpsLocation.isBlank()) {
                User saved = userService.findByUsername(username);
                userService.updateGpsLocation(saved.getId(), gpsLocation);
            }

            redirect.addFlashAttribute("successMsg", "Account created! Please log in.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMsg", e.getMessage());
            return "register";
        } catch (IllegalStateException e) {
            model.addAttribute("errorMsg", "Registration failed: " + e.getMessage());
            return "register";
        }
    }

    /**
     * GET /dashboard - redirect by role after login
     */
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        if (auth == null) {
            return "redirect:/login";
        }
        if (auth.getAuthorities() == null) {
            return "redirect:/login";
        }
        String role = auth.getAuthorities().stream()
                .findFirst()
                .map(authority -> authority.getAuthority())
                .orElse("");
        return switch (role) {
            case "ROLE_ADMIN" ->
                "redirect:/admin";
            case "ROLE_FARMER" ->
                "redirect:/farmer/listings";
            case "ROLE_BUYER" ->
                "redirect:/marketplace";
            default ->
                "redirect:/login";
        };
    }
}
