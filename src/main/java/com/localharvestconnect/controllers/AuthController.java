package com.localharvestconnect.controllers;

import com.localharvestconnect.models.User;
import com.localharvestconnect.services.UserService;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private static final Path FARMER_DOCUMENTS_DIR = Paths.get("uploads", "farmer-documents");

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
            @RequestParam(required = false) String gpsLocation,
            @RequestParam(required = false) String idNumber,
            @RequestParam(required = false) String organisationSize,
            @RequestParam(required = false) MultipartFile idDocument,
            @RequestParam(required = false) MultipartFile landDeedDocument,
            @RequestParam(required = false) MultipartFile farmRegistrationDocument,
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
            String savedIdDocument = null;
            String savedLandDeedDocument = null;
            String savedFarmRegistrationDocument = null;

            if (userRole == User.Role.FARMER) {
                String farmerValidationError = validateFarmerRegistration(
                        gpsLocation, idNumber,
                        idDocument, landDeedDocument, farmRegistrationDocument);
                if (farmerValidationError != null) {
                    redirect.addFlashAttribute("errorMsg", farmerValidationError);
                    return "redirect:/register";
                }

                savedIdDocument = storeFarmerDocument(username, "national-id", idDocument);
                savedLandDeedDocument = storeFarmerDocument(username, "land-deed", landDeedDocument);
                savedFarmRegistrationDocument = storeFarmerDocument(
                        username, "farm-registration", farmRegistrationDocument);
            }

            userService.register(fullName, username, password, userRole,
                    email, phone, province, null, gpsLocation, idNumber,
                    organisationSize, savedIdDocument,
                    savedLandDeedDocument, savedFarmRegistrationDocument);

            String msg = userRole == User.Role.FARMER
                    ? "Account created successfully! Please wait for admin verification before you can list produce."
                    : "Account created successfully! You can now sign in.";
            redirect.addFlashAttribute("successMsg", msg);
            return "redirect:/login";

        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/register";
        } catch (IOException e) {
            redirect.addFlashAttribute("errorMsg",
                    "Registration failed: could not save uploaded farmer documents.");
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

    private String validateFarmerRegistration(
            String gpsLocation,
            String idNumber,
            MultipartFile idDocument,
            MultipartFile landDeedDocument,
            MultipartFile farmRegistrationDocument) {
        if (gpsLocation == null || gpsLocation.isBlank()) {
            return "Address is required for farmer registration.";
        }
        if (idNumber == null || idNumber.isBlank()) {
            return "ID number is required for farmer registration.";
        }
        if (!isPdf(idDocument) || !isPdf(landDeedDocument) || !isPdf(farmRegistrationDocument)) {
            return "All farmer supporting documents must be uploaded as PDF files.";
        }
        return null;
    }

    private boolean isPdf(MultipartFile file) {
        return file != null
                && !file.isEmpty()
                && file.getOriginalFilename() != null
                && file.getOriginalFilename().toLowerCase().endsWith(".pdf");
    }

    private String storeFarmerDocument(String username, String label, MultipartFile file) throws IOException {
        Files.createDirectories(FARMER_DOCUMENTS_DIR);
        String safeUsername = username.replaceAll("[^a-zA-Z0-9_-]", "_");
        String timestamp = DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now());
        String filename = safeUsername + "-" + label + "-" + timestamp + ".pdf";
        Path target = FARMER_DOCUMENTS_DIR.resolve(filename);

        try (InputStream in = file.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return filename;
    }
}
