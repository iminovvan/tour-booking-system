package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.model.Role;
import com.nargiza.tourbooking.model.enums.RoleName;

import java.util.Optional;

public interface RoleDao extends CrudDao<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
