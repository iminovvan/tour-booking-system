package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.exception.DaoException;
import com.nargiza.tourbooking.model.Role;
import com.nargiza.tourbooking.model.enums.RoleName;

import java.util.Optional;

public interface RoleDao extends CrudDao<Role, Long> {
    /**
     * Finds a role by name.
     *
     * @param name role name to search for
     * @return an {@link Optional} containing the found role or an empty {@link Optional} if no role exists
     *         with the specified name
     * @throws DaoException if a data access error occurs
     */
    Optional<Role> findByName(RoleName name);
}
