package com.nargiza.tourbooking.model;

import java.math.BigDecimal;
import java.util.Objects;

public class Tour {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private int durationDays;
    private int availableSeats;
    private Location location;
    private boolean active;

    public Tour() {

    }

    public Tour(Long id, String title, String description, BigDecimal price, int durationDays, int availableSeats, Location location, boolean active) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.durationDays = durationDays;
        this.availableSeats = availableSeats;
        this.location = location;
        this.active = active;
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

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    @Override
    public String toString() {
        return "Tour{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", durationDays=" + durationDays +
                ", availableSeats=" + availableSeats +
                ", location=" + location +
                ", active=" + active +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Tour tour = (Tour) o;
        return Objects.equals(id, tour.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
