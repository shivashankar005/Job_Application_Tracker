package com.jobtracker.controller;

import com.jobtracker.entity.User;
import com.jobtracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/user/login";
    }

    @GetMapping("/user/login")
    public String userLogin(@RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid email or password");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "Logged out successfully");
        }
        return "user-login";
    }

    @GetMapping("/admin/login")
    public String adminLoginPage(@RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid admin credentials");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "Logged out successfully");
        }
        return "admin-login";
    }

    @GetMapping("/admin/register")
    public String adminRegisterPage(Model model) {
        model.addAttribute("user", new User());
        return "admin-register";
    }

    @GetMapping("/login")
    public String legacyLoginRedirect() {
        return "redirect:/user/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
            @RequestParam("confirmPassword") String confirmPassword,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (!user.getPassword().equals(confirmPassword)) {
            bindingResult.rejectValue("password", "password.mismatch", "Password and confirm password must match");
        }

        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("successMessage", "Registration successful. Please login.");
            return "redirect:/user/login";
        } catch (IllegalArgumentException ex) {
            if ("Email already registered".equals(ex.getMessage())) {
                bindingResult.rejectValue("email", "email.duplicate", ex.getMessage());
            } else {
                bindingResult.reject("register.failed", ex.getMessage());
            }
            return "register";
        }
    }

    @PostMapping("/admin/register")
    public String registerAdmin(@Valid @ModelAttribute("user") User user,
            @RequestParam("confirmPassword") String confirmPassword,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (!user.getPassword().equals(confirmPassword)) {
            bindingResult.rejectValue("password", "password.mismatch", "Password and confirm password must match");
        }

        if (bindingResult.hasErrors()) {
            return "admin-register";
        }

        try {
            userService.registerAdmin(user);
            redirectAttributes.addFlashAttribute("successMessage", "Admin account created. Please login.");
            return "redirect:/admin/login";
        } catch (IllegalArgumentException ex) {
            if ("Email already registered".equals(ex.getMessage())) {
                bindingResult.rejectValue("email", "email.duplicate", ex.getMessage());
            } else {
                bindingResult.reject("register.failed", ex.getMessage());
            }
            return "admin-register";
        }
    }
}
