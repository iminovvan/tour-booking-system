package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.model.Tour;
import com.nargiza.tourbooking.model.enums.TourStatusName;

import java.util.List;

public interface TourDao extends CrudDao<Tour, Long> {
    List<Tour> findByLocationId(Long locationId);

    List<Tour> findByManagerId(Long managerId);

    List<Tour> findByStatusName(TourStatusName statusName);

    PageResult<Tour> findPageByStatusName(TourStatusName statusName, int page, int size);

    PageResult<Tour> findPageByManagerId(Long managerId, int page, int size);

    PageResult<Tour> findPage(int page, int size);

    void updateStatus(Long tourId, Long statusId);
}
