package ru.university.retail.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.university.retail.dto.UserDto;
import ru.university.retail.exception.ResourceNotFoundException;
import ru.university.retail.mapper.UserMapper;
import ru.university.retail.model.Role;
import ru.university.retail.model.User;
import ru.university.retail.repository.RoleRepository;
import ru.university.retail.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UserDto> getUsers() {
        log.info("Получение списка всех пользователей");
        return userRepository.findAll().stream()
                .map(UserMapper::userToUserDto).toList();
    }

    public UserDto create(UserDto userDto) {
        log.info("Создание пользователя: {}", userDto.username());
        User user = UserMapper.userDtoToUser(userDto);

        Set<Role> roles = new HashSet<>();
        if (userDto.role() != null) {
            for (String roleTitle : userDto.role()) {
                Role role = roleRepository.findByTitle(roleTitle).orElseThrow(
                        () -> new ResourceNotFoundException("Role not found: " + roleTitle));
                roles.add(role);
            }
        }

        user.setRoles(roles);
        user.setPassword(passwordEncoder.encode(userDto.password()));

        return UserMapper.userToUserDto(userRepository.save(user));
    }

    public UserDto getUser(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(
                () -> new ResourceNotFoundException("User not found"));
        return UserMapper.userToUserDto(user);
    }

    public UserDto getUser(String username) {
        User user = userRepository.findByUsername(username).orElseThrow(
                () -> new ResourceNotFoundException("User not found"));
        return UserMapper.userToUserDto(user);
    }

    public UserDto updateUser(Long userId, UserDto userDto) {
        log.info("Обновление пользователя id={}", userId);
        User user = userRepository.findById(userId).orElseThrow(
                () -> new ResourceNotFoundException("User not found"));

        Set<Role> roles = new HashSet<>();
        if (userDto.role() != null) {
            for (String roleTitle : userDto.role()) {
                Role role = roleRepository.findByTitle(roleTitle).orElseThrow(
                        () -> new ResourceNotFoundException("Role not found: " + roleTitle));
                roles.add(role);
            }
        }

        user.setUsername(userDto.username());
        user.setPassword(passwordEncoder.encode(userDto.password()));
        user.setRoles(roles);

        return UserMapper.userToUserDto(userRepository.save(user));
    }

    public String deleteUser(Long userId) {
        log.info("Удаление пользователя id={}", userId);
        User user = userRepository.findById(userId).orElseThrow(
                () -> new RuntimeException("User not found"));

        userRepository.delete(user);

        return String.format("User with %d deleted successfully", userId);
    }

}
