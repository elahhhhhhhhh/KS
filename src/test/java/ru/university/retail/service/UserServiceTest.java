package ru.university.retail.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import ru.university.retail.dto.UserDto;
import ru.university.retail.exception.ResourceNotFoundException;
import ru.university.retail.model.Role;
import ru.university.retail.model.User;
import ru.university.retail.repository.RoleRepository;
import ru.university.retail.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private Role role;
    private User user;

    @BeforeEach
    void setUp() {
        role = Role.builder().id(1L).title("USER").permissions(new HashSet<>()).build();
        user = User.builder().id(1L).username("user1").password("enc").roles(Set.of(role)).build();
    }

    @Test
    @DisplayName("getUsers: должен возвращать список пользователей")
    void getUsers_ShouldReturnList() {
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserDto> result = userService.getUsers();

        assertEquals(1, result.size());
        assertEquals("user1", result.get(0).username());
    }

    @Test
    @DisplayName("create: должен сохранять пользователя с зашифрованным паролем")
    void create_ShouldSaveUser() {
        UserDto dto = new UserDto(null, "user1", "rawPass", Set.of("USER"), Set.of());
        when(roleRepository.findByTitle("USER")).thenReturn(Optional.of(role));
        when(passwordEncoder.encode("rawPass")).thenReturn("enc");
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserDto result = userService.create(dto);

        assertEquals("user1", result.username());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("getUser: должен выбрасывать ResourceNotFoundException, если пользователь не найден")
    void getUser_WhenNotFound_ShouldThrow() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUser(99L));
    }

    @Test
    @DisplayName("deleteUser: должен удалять пользователя")
    void deleteUser_ShouldDeleteAndReturnMessage() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        String result = userService.deleteUser(1L);

        verify(userRepository).delete(user);
        assertEquals("User with 1 deleted successfully", result);
    }
}
