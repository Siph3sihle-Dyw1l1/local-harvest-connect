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

    /** GET /login */
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error",  required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {
        if (error  != null) model.addAttribute("errorMsg",
                "Invalid username or password. Please try again.");
        if (logout != null) model.addAttribute("successMsg",
                "You have been signed out successfully.");
        return "login";
    }

    /** GET /register */
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /** POST /register */
    @PostMapping("/register")
    public String processRegister(
            @RequestParam String fullName,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam String role,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false, defaultValue = "Gauteng") String province,
            @RequestParam(required = false) String organisationSize,
            RedirectAttributes redirect) {

        // ── Page-level validation ──────────────────────────────────────────
        if (fullName == null || fullName.isBlank()) {
            redirect.addFlashAttribute("errorMsg", "Full name is required.");
            return "redirect:/register";
        }
        if (username == null || username.isBlank()) {
            redirect.addFlashAttribute("errorMsg", "Username is required.");
            return "redirect:/register";
        }
        if (username.length() < 3 || username.length() > 30) {
            redirect.addFlashAttribute("errorMsg", "Username must be between 3 and 30 characters.");
            return "redirect:/register";
        }
        if (password == null || password.length() < 6) {
            redirect.addFlashAttribute("errorMsg", "Password must be at least 6 characters.");
            return "redirect:/register";
        }
        if (!password.equals(confirmPassword)) {
            redirect.addFlashAttribute("errorMsg", "Passwords do not match. Please try again.");
            return "redirect:/register";
        }
        if (email != null && !email.isBlank() && !email.contains("@")) {
            redirect.addFlashAttribute("errorMsg", "Please enter a valid email address.");
            return "redirect:/register";
        }

        try {
            User.Role userRole = User.Role.valueOf(role.toUpperCase());
            userService.register(fullName, username, password, userRole,
                    email, phone, province, organisationSize);

            String msg = userRole == User.Role.FARMER
                    ? "Account created successfully! Please wait for admin verification before you can list produce."
                    : "Account created successfully! You can now sign in.";
            redirect.addFlashAttribute("successMsg", msg);
            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/register";
        } catch (Exception e) {
            redirect.addFlashAttribute("errorMsg",
                    "Registration failed: " + e.getMessage());
            return "redirect:/register";
        }
    }

    /** GET /dashboard — redirect by role after login */
    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        if (auth == null) return "redirect:/login";
        String role = auth.getAuthorities().iterator().next().getAuthority();
        return switch (role) {
            case "ROLE_ADMIN"  -> "redirect:/admin";
            case "ROLE_FARMER" -> "redirect:/farmer/listings";
            case "ROLE_BUYER"  -> "redirect:/marketplace";
            default            -> "redirect:/login";
        };
    }
}
