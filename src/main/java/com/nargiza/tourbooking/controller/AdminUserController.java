package com.nargiza.tourbooking.controller;

import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.UnauthorizedException;
import com.nargiza.tourbooking.exception.ValidationException;
import com.nargiza.tourbooking.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String findAll(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin-users";
    }

    @PostMapping("/{id}/block")
    public String block(@PathVariable("id") Long id, Authentication authentication) {
        User user = findUser(id);
        preventSelfManagement(user, authentication);
        userService.block(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/{id}/unblock")
    public String unblock(@PathVariable("id") Long id, Authentication authentication) {
        User user = findUser(id);
        preventSelfManagement(user, authentication);
        userService.unblock(id);
        return "redirect:/admin/users";
    }

    private User findUser(Long id) {
        return userService.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found."));
    }

    private void preventSelfManagement(User targetUser, Authentication authentication) {
        User currentUser = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found."));

        if (targetUser.getId().equals(currentUser.getId())) {
            throw new ValidationException("You cannot manage your own account here.");
        }
    }
}
