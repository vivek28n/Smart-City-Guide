package com.smartcityguide.controller;

import com.smartcityguide.dto.RegisterRequest;
import com.smartcityguide.exception.DuplicateResourceException;
import com.smartcityguide.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) model.addAttribute("loginError", "Invalid username or password.");
        if (logout != null) model.addAttribute("logoutMessage", "You have been logged out successfully.");
        return "public/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "public/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute RegisterRequest request,
                           BindingResult result,
                           Model model,
                           RedirectAttributes ra) {
        if (result.hasErrors()) {
            return "public/register";
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            model.addAttribute("passwordError", "Passwords do not match");
            return "public/register";
        }
        try {
            userService.register(request);
            ra.addFlashAttribute("successMessage", "Account created! Please log in.");
            return "redirect:/auth/login";
        } catch (DuplicateResourceException e) {
            model.addAttribute("errorMessage", e.getMessage());
            return "public/register";
        }
    }
}
