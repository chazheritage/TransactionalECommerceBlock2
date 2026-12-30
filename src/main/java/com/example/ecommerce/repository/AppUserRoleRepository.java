package com.example.ecommerce.repository;

import com.example.ecommerce.model.AppUserRole;
import com.example.ecommerce.model.AppUserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppUserRoleRepository
        extends JpaRepository<AppUserRole, AppUserRoleId> {

    List<AppUserRole> findByUserUserId(Integer userId);

    boolean existsByUser_UserIdAndRole_RoleName(
            Integer userId,
            String roleName
    );
}