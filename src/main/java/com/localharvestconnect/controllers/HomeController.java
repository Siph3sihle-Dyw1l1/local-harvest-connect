package com.localharvestconnect.controllers;

import com.localharvestconnect.repositories.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final UserRepository userRepository;

    public HomeController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping({"/", ""})
    public String home(Authentication authentication, Model model) {
        if (userRepository.count() == 0) {
            return "redirect:/setup";
        }
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/dashboard";
        }

        model.addAttribute("hasUsers", true);
        return "landing";
    }
}
