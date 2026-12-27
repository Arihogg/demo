package com.example.demo.service;

import com.example.demo.mapper.UserMapper;
import com.example.demo.model.AppUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;
    @InjectMocks
    private UserService userService;

    @Test
    void registersUserWithBcryptHash() {
        when(userMapper.findByUsername("player_one")).thenReturn(null);
        when(passwordEncoder.encode("secret1")).thenReturn("bcrypt-hash");

        userService.register("  player_one  ", "secret1", "secret1");

        ArgumentCaptor<AppUser> captor = ArgumentCaptor.forClass(AppUser.class);
        verify(userMapper).insert(captor.capture());
        AppUser saved = captor.getValue();
        assertEquals("player_one", saved.getUsername());
        assertEquals("bcrypt-hash", saved.getPasswordHash());
        assertTrue(saved.isEnabled());
    }

    @Test
    void rejectsInvalidRegistration() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.register("ab", "secret1", "secret1"));
        assertThrows(IllegalArgumentException.class,
                () -> userService.register("player", "12345", "12345"));
        assertThrows(IllegalArgumentException.class,
                () -> userService.register("player", "secret1", "secret2"));
        verify(userMapper, never()).insert(org.mockito.ArgumentMatchers.any(AppUser.class));
    }

    @Test
    void rejectsDuplicateUsername() {
        AppUser existing = new AppUser();
        existing.setId(1L);
        existing.setUsername("player");
        when(userMapper.findByUsername("player")).thenReturn(existing);

        assertThrows(IllegalArgumentException.class,
                () -> userService.register("player", "secret1", "secret1"));
        verify(passwordEncoder, never()).encode("secret1");
    }

    @Test
    void loadsEnabledUserForSpringSecurity() {
        AppUser user = new AppUser();
        user.setId(7L);
        user.setUsername("player");
        user.setPasswordHash("hash");
        user.setEnabled(true);
        when(userMapper.findByUsername("player")).thenReturn(user);

        UserDetails details = userService.loadUserByUsername("player");

        assertEquals("player", details.getUsername());
        assertEquals("hash", details.getPassword());
        assertTrue(details.isEnabled());
        assertFalse(details.getAuthorities().isEmpty());
    }

    @Test
    void unknownUsernameIsRejected() {
        when(userMapper.findByUsername("nobody")).thenReturn(null);
        assertThrows(UsernameNotFoundException.class, () -> userService.loadUserByUsername("nobody"));
    }

    @Test
    void loadsAdminAuthority() {
        AppUser user = new AppUser();
        user.setId(8L);
        user.setUsername("admin");
        user.setPasswordHash("hash");
        user.setRole(AppUser.ROLE_ADMIN);
        user.setEnabled(true);
        when(userMapper.findByUsername("admin")).thenReturn(user);

        UserDetails details = userService.loadUserByUsername("admin");

        assertTrue(details.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority())));
    }

    @Test
    void adminCannotChangeOwnRole() {
        AppUser admin = new AppUser();
        admin.setId(1L);
        admin.setRole(AppUser.ROLE_ADMIN);
        admin.setEnabled(true);
        when(userMapper.findById(1L)).thenReturn(admin);

        assertThrows(IllegalArgumentException.class,
                () -> userService.updateRole(1L, AppUser.ROLE_USER, 1L));
        verify(userMapper, never()).updateRole(1L, AppUser.ROLE_USER);
    }

    @Test
    void lastAdminCannotBeDemoted() {
        AppUser admin = new AppUser();
        admin.setId(2L);
        admin.setRole(AppUser.ROLE_ADMIN);
        admin.setEnabled(true);
        when(userMapper.findById(2L)).thenReturn(admin);
        when(userMapper.countByRole(AppUser.ROLE_ADMIN)).thenReturn(1L);

        assertThrows(IllegalArgumentException.class,
                () -> userService.updateRole(2L, AppUser.ROLE_USER, 1L));
        verify(userMapper, never()).updateRole(2L, AppUser.ROLE_USER);
    }

    @Test
    void adminCannotDisableSelf() {
        AppUser admin = new AppUser();
        admin.setId(1L);
        admin.setRole(AppUser.ROLE_ADMIN);
        admin.setEnabled(true);
        when(userMapper.findById(1L)).thenReturn(admin);

        assertThrows(IllegalArgumentException.class, () -> userService.toggleEnabled(1L, 1L));
    }
}
