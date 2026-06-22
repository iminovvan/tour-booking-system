package com.nargiza.tourbooking.dao;

import com.nargiza.tourbooking.dto.PageResult;
import com.nargiza.tourbooking.model.User;
import com.nargiza.tourbooking.model.enums.RoleName;

import java.util.List;
import java.util.Optional;

public interface UserDao extends CrudDao<User, Long> {
    Optional<User> findByEmail(String email);

    Optional<User> findByPhoneNumber(String phoneNumber);

    List<User> findByRoleName(RoleName roleName);

    PageResult<User> findPage(int page, int size);

    void blockById(Long id);

    void unblockById(Long id);
}
