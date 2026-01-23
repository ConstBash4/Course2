package ru.vasilkov.Course2Application.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.vasilkov.Course2Application.dto.UserDto;
import ru.vasilkov.Course2Application.entity.Role;
import ru.vasilkov.Course2Application.entity.User;
import ru.vasilkov.Course2Application.repository.RoleRepository;
import ru.vasilkov.Course2Application.repository.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           RoleRepository roleRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDto register(UserDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username is already taken");
        }

        User u = User.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword())) // хешируем!
                .enabled(true)
                .build();

        Role userRole = roleRepository.findByName("READ_ONLY")
                .orElseThrow(() -> new IllegalStateException("Role READ_ONLY not found"));

        Set<Role> roles = u.getRoles();
        if (roles == null) {
            roles = new HashSet<>();
            u.setRoles(roles);
        }
        roles.add(userRole);
        u.setEnabled(true);
        User saved = userRepository.save(u);
        return toDto(saved);
    }

    public UserDto create(UserDto dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username is already taken");
        }

        User user = User.builder()
                .username(dto.getUsername())
                .password(passwordEncoder.encode(dto.getPassword()))
                .enabled(true)
                .build();

        Set<Role> roles = resolveRoles(dto.getRoles());
        user.setRoles(roles);

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    public UserDto getUser(Long id) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return toDto(u);
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public UserDto updateUser(Long id, UserDto dto) {
        User u = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        u.setUsername(dto.getUsername());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            u.setPassword(passwordEncoder.encode(dto.getPassword()));
        }

        if (dto.getRoles() != null) {
            Set<Role> roleList = roleRepository.findByNameIn(dto.getRoles());

            if (roleList.size() != dto.getRoles().size()) {
                throw new IllegalArgumentException("Some roles in DTO do not exist");
            }

            u.setRoles(roleList);
        }

        User updated = userRepository.save(u);
        return toDto(updated);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public Optional<UserDto> findByUsername(String username) {
        return userRepository.findByUsername(username)
                .map(this::toDto);
    }

    public Optional<UserDto> findById(Long userId) {
        return userRepository.findById(userId)
                .map(this::toDto);
    }

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    private UserDto toDto(User u) {
        return UserDto.builder()
                .id(u.getId())
                .username(u.getUsername())
                .enabled(u.isEnabled())
                .roles(u.getRoles()
                        .stream()
                        .map(Role::getName)
                        .collect(Collectors.toSet()))
                .build();
    }

    private Set<Role> resolveRoles(Set<String> roleNames) {
        if (roleNames == null || roleNames.isEmpty()) {
            Role readOnly = roleRepository.findByName("READ_ONLY")
                    .orElseThrow(() ->
                            new IllegalStateException("Role READ_ONLY not found"));
            return Set.of(readOnly);
        }

        if (roleNames.size() > 1) {
            throw new IllegalArgumentException(
                    "User can have only one role, but got: " + roleNames);
        }

        String roleName = roleNames.iterator().next();
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Role '" + roleName + "' not found"));
        return Set.of(role);
    }
}
