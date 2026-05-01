package com.localharvestconnect.controllers;

import com.localharvestconnect.models.User;
import com.localharvestconnect.services.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * AuthController — handles /login, /register, /logout.
 * Spring Security processes the actual login form submission at /login (POST).
 * This controller only handles the page rendering and registration logic.
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /** GET /login — render login.jsp */
    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error",  required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            Model model) {
        if (error  != null) model.addAttribute("errorMsg", "Invalid username or password.");
        if (logout != null) model.addAttribute("logoutMsg", "You have been logged out.");
        return "login";  // → WEB-INF/views/login.jsp
    }

    /** GET /register — render register.jsp */
    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("roles",     User.Role.values());
        model.addAttribute("provinces", new String[]{
            "Gauteng","Western Cape","KwaZulu-Natal","Eastern Cape",
            "Free State","Limpopo","Mpumalanga","North West","Northern Cape"
        });
        return "register";  // → WEB-INF/views/register.jsp
    }

    /** POST /register — process registration form */
    @PostMapping("/register")
    public String processRegister(
            @RequestParam String fullName,
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String role,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false, defaultValue = "Gauteng") String province,
            @RequestParam(required = false) String organisationSize,
            RedirectAttributes redirect) {

        try {
            User.Role userRole = User.Role.valueOf(role.toUpperCase());
            userService.register(fullName, username, password, userRole,
                                 email, phone, province, organisationSize);
            redirect.addFlashAttribute("successMsg",
                "Account created! Please log in. Farmers require admin verification before full access.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/register";
        }
    }

    /** GET /dashboard — redirect by role after login */
    @GetMapping("/dashboard")
    public String dashboard(org.springframework.security.core.Authentication auth) {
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
