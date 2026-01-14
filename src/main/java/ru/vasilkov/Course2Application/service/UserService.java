package ru.vasilkov.Course2Application.service;

import ru.vasilkov.Course2Application.dto.UserDto;
import ru.vasilkov.Course2Application.entity.Role;

import java.util.List;
import java.util.Optional;

public interface UserService {
    UserDto register(UserDto dto);
    UserDto create(UserDto dto);
    UserDto getUser(Long id);
    List<UserDto> getAllUsers();
    UserDto updateUser(Long id, UserDto dto);
    void deleteUser(Long id);
    Optional<UserDto> findByUsername(String username);
    Optional<UserDto> findById(Long userId);
    List<Role> getAllRoles();
}
