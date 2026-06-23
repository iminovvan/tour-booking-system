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

    /**
     * Handles GET /login requests to the login page.
     * <p>
     * Spring maps the incoming GET /login request to this method.
     * This method returns login view name, which is then resolved and rendered for the user.
     * </p>
     *
     * @return the login page view name
     */
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    /**
     * Handles GET /register requests.
     * <p>
     * Spring maps the incoming GET /register request to this method.
     * This method creates new empty {@link RegisterRequest} object and
     * puts it into the page model under the "registration" name.
     * Thymeleaf later uses this DTO to bind registration form fields before rendering the page for the user.
     * </p>
     *
     * @param model used to pass data from the controller to the view
     * @return the registration page view name
     */
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("registration", new RegisterRequest());
        return "register";
    }

    /**
     * Handles POST /register requests.
     * <p>
     * Spring maps the incoming POST /register request to this method.
     * Before invoking the method, Spring creates a {@link RegisterRequest}
     * DTO, binds the submitted form data to it, validates it because of
     * {@code @Valid}, and stores any validation errors in the {@link BindingResult}.
     * <p>
     * If validation errors are present, the registration page is rendered again.
     * Otherwise, the registration request is passed to the Service layer to create a new user account.
     * After successful registration, the user is redirected to the login page.
     *
     * @param request registration data submitted by the user
     * @param bindingResult validation errors produced during DTO binding and validation
     * @return the view name to render or redirect to
     */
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
