package com.nargiza.tourbooking.model;

import com.nargiza.tourbooking.model.enums.BookingStatusName;

import java.util.Objects;

public class BookingStatus {
    private Long id;
    private BookingStatusName name;

    public BookingStatus() {

    }

    public BookingStatus(Long id) {
        this.id = id;
    }

    public BookingStatus(Long id, BookingStatusName name) {
        this.id = id;
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BookingStatusName getName() {
        return name;
    }

    public void setName(BookingStatusName name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "BookingStatus{" +
                "id=" + id +
                ", name=" + name +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        BookingStatus that = (BookingStatus) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
