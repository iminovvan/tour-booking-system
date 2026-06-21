package com.nargiza.tourbooking.controller;

import com.nargiza.tourbooking.dto.BookingCreateRequest;
import com.nargiza.tourbooking.model.Booking;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.service.BookingService;
import com.nargiza.tourbooking.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class BookingController {
    private final BookingService bookingService;
    private final UserService userService;

    public BookingController(BookingService bookingService, UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @PostMapping("/bookings")
    public String create(@ModelAttribute BookingCreateRequest request, Authentication authentication) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found."));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setTour(new Tour(request.getTourId()));
        booking.setBookedSeats(request.getBookedSeats());

        bookingService.create(booking);

        return "redirect:/bookings";
    }

    @GetMapping("/bookings")
    public String findMyBookings(Authentication authentication, Model model) {
        User user = currentUser(authentication);
        model.addAttribute("bookings", bookingService.findByUserId(user.getId()));
        return "bookings";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable("id") Long id, Authentication authentication) {
        User user = currentUser(authentication);
        Booking booking = bookingService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot cancel this booking.");
        }

        bookingService.cancel(id);
        return "redirect:/bookings";
    }

    @GetMapping("/manager/bookings")
    public String findManagerBookings(Authentication authentication, Model model) {
        User manager = currentUser(authentication);
        model.addAttribute("bookings", bookingService.findByManagerId(manager.getId()));
        return "manager-bookings";
    }

    @PostMapping("/bookings/{id}/confirm")
    public String confirm(@PathVariable("id") Long id, Authentication authentication) {
        User manager = currentUser(authentication);
        Booking booking = bookingService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found."));

        if (!booking.getTour().getManager().getId().equals(manager.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot confirm this booking.");
        }

        bookingService.confirm(id);
        return "redirect:/manager/bookings";
    }

    private User currentUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found."));
    }
}
