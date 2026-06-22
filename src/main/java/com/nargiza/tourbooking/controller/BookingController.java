package com.nargiza.tourbooking.controller;

import com.nargiza.tourbooking.dto.BookingCreateRequest;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.exception.AccessDeniedException;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.UnauthorizedException;
import com.nargiza.tourbooking.model.Booking;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.service.BookingService;
import com.nargiza.tourbooking.service.TourService;
import com.nargiza.tourbooking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BookingController {
    private static final int BOOKINGS_PER_PAGE = 6;
    private final BookingService bookingService;
    private final TourService tourService;
    private final UserService userService;

    public BookingController(BookingService bookingService, TourService tourService, UserService userService) {
        this.bookingService = bookingService;
        this.tourService = tourService;
        this.userService = userService;
    }

    @PostMapping("/bookings")
    public String create(@Valid @ModelAttribute("booking") BookingCreateRequest request, BindingResult bindingResult,
                         Authentication authentication, Model model) {
        if (bindingResult.hasErrors()) {
            Tour tour = request.getTourId() == null ? null : bookingTour(request.getTourId());

            if (tour == null) {
                throw new NotFoundException("Tour not found.");
            }

            model.addAttribute("tour", tour);
            return "tour-details";
        }

        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found."));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setTour(new Tour(request.getTourId()));
        booking.setBookedSeats(request.getBookedSeats());

        bookingService.create(booking);

        return "redirect:/bookings";
    }

    @GetMapping("/bookings")
    public String findMyBookings(@RequestParam(name = "page", defaultValue = "0") int page,
                                 Authentication authentication, Model model) {
        User user = currentUser(authentication);
        PageResult<Booking> bookingPage = bookingService.findPageByUserId(user.getId(), page, BOOKINGS_PER_PAGE);
        model.addAttribute("bookings", bookingPage.getContent());
        model.addAttribute("page", bookingPage);
        return "bookings";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable("id") Long id, Authentication authentication) {
        User user = currentUser(authentication);
        Booking booking = bookingService.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found."));

        if (!booking.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You cannot cancel this booking.");
        }

        bookingService.cancel(id);
        return "redirect:/bookings";
    }

    @GetMapping("/manager/bookings")
    public String findManagerBookings(@RequestParam(name = "page", defaultValue = "0") int page,
                                      Authentication authentication, Model model) {
        User manager = currentUser(authentication);
        PageResult<Booking> bookingPage = bookingService.findPageByManagerId(manager.getId(), page, BOOKINGS_PER_PAGE);
        model.addAttribute("bookings", bookingPage.getContent());
        model.addAttribute("page", bookingPage);
        return "manager-bookings";
    }

    @PostMapping("/bookings/{id}/confirm")
    public String confirm(@PathVariable("id") Long id, Authentication authentication) {
        User manager = currentUser(authentication);
        Booking booking = bookingService.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking not found."));

        if (!booking.getTour().getManager().getId().equals(manager.getId())) {
            throw new AccessDeniedException("You cannot confirm this booking.");
        }

        bookingService.confirm(id);
        return "redirect:/manager/bookings";
    }

    private User currentUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found."));
    }

    private Tour bookingTour(Long tourId) {
        return tourService.findById(tourId)
                .orElse(null);
    }
}
