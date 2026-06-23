package com.nargiza.tourbooking.controller;

import com.nargiza.tourbooking.dto.RegisterRequest;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registration", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registration") RegisterRequest request,
            BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            logger.warn("Registration form rejected: {} validation error(s)", bindingResult.getErrorCount());
            return "register";
        }

        try {
            authService.register(request);
            return "redirect:/login?registered";
        } catch (ValidationException exception) {
            logger.warn("Registration rejected: {}", exception.getMessage());
            bindingResult.reject("registration", exception.getMessage());
            return "register";
        }
    }
}
