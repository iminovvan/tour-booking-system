package com.nargiza.tourbooking.model;

import com.nargiza.tourbooking.model.enums.TourStatusName;

import java.util.Objects;

public class TourStatus {
    private Long id;
    private TourStatusName name;

    public TourStatus() {

    }

    public TourStatus(Long id, TourStatusName name) {
        this.id = id;
        this.name = name;
    }

    public TourStatus(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TourStatusName getName() {
        return name;
    }

    public void setName(TourStatusName name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "TourStatus{" +
                "id=" + id +
                ", name=" + name +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        TourStatus that = (TourStatus) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
