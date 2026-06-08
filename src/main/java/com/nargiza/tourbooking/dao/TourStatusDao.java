package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.model.TourStatus;
import com.nargiza.tourbooking.model.enums.TourStatusName;

import java.util.Optional;

public interface TourStatusDao extends CrudDao<TourStatus, Long> {
    Optional<TourStatus> findByName(TourStatusName name);
}
