package com.bradescosafeid.auth_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.bradescosafeid.auth_service.model.UserDto;

@Repository
public interface UserDtoRepository extends JpaRepository<UserDto, Integer> {
    public UserDto findByUsername(String username);
}
