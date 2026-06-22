package com.nargiza.tourbooking.controller;

import com.nargiza.tourbooking.dto.TourCreateRequest;
import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.dto.BookingCreateRequest;
import com.nargiza.tourbooking.exception.AccessDeniedException;
import com.nargiza.tourbooking.exception.NotFoundException;
import com.nargiza.tourbooking.exception.UnauthorizedException;
import com.nargiza.tourbooking.model.Location;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.TourStatusName;
import com.nargiza.tourbooking.service.LocationService;
import com.nargiza.tourbooking.service.TourService;
import com.nargiza.tourbooking.service.UserService;
import jakarta.validation.Valid;

import java.time.LocalDate;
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
public class TourController {
    private static final int TOURS_PER_PAGE = 6;

    private final TourService tourService;
    private final LocationService locationService;
    private final UserService userService;

    public TourController(TourService tourService, LocationService locationService, UserService userService) {
        this.tourService = tourService;
        this.locationService = locationService;
        this.userService = userService;
    }

    @GetMapping("/tours")
    public String findAll(@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
        // The public catalogue contains only tours approved by an admin.
        PageResult<Tour> tourPage = tourService.findPageByStatus(TourStatusName.APPROVED, page, TOURS_PER_PAGE);
        model.addAttribute("tours", tourPage.getContent());
        model.addAttribute("page", tourPage);
        return "tours";
    }

    @GetMapping("/tours/{id}")
    public String findById(@PathVariable("id") Long id, Authentication authentication, Model model) {
        Tour tour = tourService.findById(id)
                .orElseThrow(() -> new NotFoundException("Tour not found."));

        if (!canViewTour(tour, authentication)) {
            throw new AccessDeniedException("You cannot view this tour.");
        }

        model.addAttribute("tour", tour);
        model.addAttribute("booking", new BookingCreateRequest());
        return "tour-details";
    }

    @GetMapping("/tours/new")
    public String showCreateForm(Model model) {
        // Create empty TourCreateRequest object named "tour" and send it to create-tour.html to render a form.
        model.addAttribute("tour", new TourCreateRequest());
        addCreateTourFormAttributes(model);
        return "create-tour";
    }

    // When manager clicks on Create Tour, web browser sends a new request.
    @PostMapping("/tours")
    // ModelAttribute tell Spring to create new TourCreateRequest object and set data submitted in the form.
    public String create(@Valid @ModelAttribute("tour") TourCreateRequest request, BindingResult bindingResult,
                         Authentication authentication, Model model) {
        // When DTO validation fails, preserve the entered data and show field messages on the same form.
        if (bindingResult.hasErrors()) {
            addCreateTourFormAttributes(model);
            return "create-tour";
        }

        Tour tour = new Tour();

        tour.setTitle(request.getTitle());
        tour.setDescription(request.getDescription());
        tour.setPrice(request.getPrice());
        tour.setDurationDays(request.getDurationDays());
        tour.setAvailableSeats(request.getAvailableSeats());
        tour.setStartDate(request.getStartDate());
        tour.setLocation(new Location(request.getLocationId()));
        tour.setManager(currentUser(authentication));
        tourService.create(tour);

        return "redirect:/tours"; // Sends manager back to tours page where a new tour should appear.
    }

    // No model required, since the method changes the data and redirects to another page. No page is rendered.
    @PostMapping("/tours/{id}/approve")
    public String approve(@PathVariable("id") Long id) { // Spring Security should restrict this to admins.
        tourService.approve(id);

        return "redirect:/tours/" + id;
    }

    @PostMapping("/tours/{id}/reject")
    public String reject(@PathVariable("id") Long id) {
        tourService.reject(id);

        return "redirect:/tours/" + id;
    }

    @GetMapping("/manager/tours")
    public String findManagerTours(@RequestParam(name = "page", defaultValue = "0") int page,
                                   Authentication authentication, Model model) {
        User manager = currentUser(authentication);
        PageResult<Tour> tourPage = tourService.findPageByManager(manager.getId(), page, TOURS_PER_PAGE);
        model.addAttribute("tours", tourPage.getContent());
        model.addAttribute("page", tourPage);
        return "manager-tours";
    }

    @GetMapping("/admin/tours")
    public String findAllForAdmin(@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
        PageResult<Tour> tourPage = tourService.findPage(page, TOURS_PER_PAGE);
        model.addAttribute("tours", tourPage.getContent());
        model.addAttribute("page", tourPage);
        return "admin-tours";
    }

    @GetMapping("/admin/tours/pending")
    public String findPendingForAdmin(@RequestParam(name = "page", defaultValue = "0") int page, Model model) {
        PageResult<Tour> tourPage = tourService.findPageByStatus(TourStatusName.PENDING, page, TOURS_PER_PAGE);
        model.addAttribute("tours", tourPage.getContent());
        model.addAttribute("page", tourPage);
        return "admin-pending-tours";
    }

    private User currentUser(Authentication authentication) {
        return userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new UnauthorizedException("Authenticated user not found."));
    }

    private boolean canViewTour(Tour tour, Authentication authentication) {
        if (tour.getStatus().getName() == TourStatusName.APPROVED) {
            return true;
        }

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));

        return isAdmin || tour.getManager().getId().equals(currentUser(authentication).getId());
    }

    private void addCreateTourFormAttributes(Model model) {
        model.addAttribute("locations", locationService.findAll());
        // The browser will not allow the manager to choose today or an earlier date.
        model.addAttribute("earliestStartDate", LocalDate.now().plusDays(1));
    }
}
