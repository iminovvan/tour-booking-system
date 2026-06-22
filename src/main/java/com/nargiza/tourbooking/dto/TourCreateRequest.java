package com.nargiza.tourbooking.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Size;

public class TourCreateRequest {
    @NotBlank(message = "Title is required.")
    @Size(min = 3, max = 100, message = "Title must contain from 3 to 100 characters.")
    private String title;

    @NotBlank(message = "Description is required.")
    @Size(min = 10, max = 2000, message = "Description must contain from 10 to 2000 characters.")
    private String description;

    @NotNull(message = "Price is required.")
    @DecimalMin(value = "0.01", message = "Price must be greater than zero.")
    private BigDecimal price;

    @Min(value = 1, message = "Duration must be at least one day.")
    private int durationDays;

    @Min(value = 1, message = "Available seats must be at least one.")
    private int availableSeats;

    @NotNull(message = "Start date is required.")
    @Future(message = "Start date must be tomorrow or later.")
    private LocalDate startDate;

    @NotNull(message = "Location is required.")
    private Long locationId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public void setDurationDays(int durationDays) {
        this.durationDays = durationDays;
    }

    public int getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(int availableSeats) {
        this.availableSeats = availableSeats;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public Long getLocationId() {
        return locationId;
    }

    public void setLocationId(Long locationId) {
        this.locationId = locationId;
    }
}
