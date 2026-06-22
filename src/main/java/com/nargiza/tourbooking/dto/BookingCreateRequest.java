package com.nargiza.tourbooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class BookingCreateRequest {
    @NotNull(message = "A tour must be selected.")
    private Long tourId;

    @Min(value = 1, message = "At least one seat must be booked.")
    private int bookedSeats;

    public Long getTourId() {
        return tourId;
    }

    public void setTourId(Long tourId) {
        this.tourId = tourId;
    }

    public int getBookedSeats() {
        return bookedSeats;
    }

    public void setBookedSeats(int bookedSeats) {
        this.bookedSeats = bookedSeats;
    }
}
