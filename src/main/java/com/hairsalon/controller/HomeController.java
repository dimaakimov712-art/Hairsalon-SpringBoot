package com.hairsalon.controller;

import com.hairsalon.model.User;
import com.hairsalon.service.SalonService;
import com.hairsalon.service.UserService;
import com.hairsalon.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final SalonService salonService;
    private final UserService userService;
    private final ReviewService reviewService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("services", salonService.findAll());
        model.addAttribute("masters", userService.findAllMasters());
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user) {
        user.setRole("CLIENT");
        userService.register(user);
        return "redirect:/login?registered";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth) {
        User user = userService.findByUsername(auth.getName()).orElseThrow();
        return switch (user.getRole()) {
            case "ADMIN" -> "redirect:/admin/dashboard";
            case "MASTER" -> "redirect:/master/dashboard";
            default -> "redirect:/client/dashboard";
        };
    }

    @GetMapping("/services")
    public String services(Model model) {
        model.addAttribute("services", salonService.findAll());
        return "services";
    }

    @GetMapping("/masters")
    public String masters(Model model) {
        model.addAttribute("masters", userService.findAllMasters());
        return "masters";
    }

    @GetMapping("/reviews")
    public String reviews(Model model) {
        model.addAttribute("reviews", reviewService.findAll());
        return "reviews";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }
}

