package com.nargiza.tourbooking.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Tour {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private int durationDays;
    private int availableSeats;
    private LocalDate startDate;
    private Location location;
    private TourStatus status;
    private User manager;

    public Tour() {

    }

    public Tour(Long id) {
        this.id = id;
    }

    public Tour(Long id, String title, String description, BigDecimal price, int durationDays, int availableSeats,
            Location location, TourStatus status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.durationDays = durationDays;
        this.availableSeats = availableSeats;
        this.location = location;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public TourStatus getStatus() {
        return status;
    }

    public void setStatus(TourStatus status) {
        this.status = status;
    }

    public User getManager() {
        return manager;
    }

    public void setManager(User manager) {
        this.manager = manager;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        Tour tour = (Tour) o;
        return Objects.equals(id, tour.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
