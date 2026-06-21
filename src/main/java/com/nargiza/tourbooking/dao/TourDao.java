package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.enums.TourStatusName;

import java.util.List;

public interface TourDao extends CrudDao<Tour, Long> {
    List<Tour> findByLocationId(Long locationId);

    List<Tour> findByManagerId(Long managerId);

    List<Tour> findByStatusName(TourStatusName statusName);

    void updateStatus(Long tourId, Long statusId);
}
