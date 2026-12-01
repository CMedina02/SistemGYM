package com.merida.tecnm.sistem_gym.web.config;

import com.merida.tecnm.sistem_gym.domain.UserAccount;
import com.merida.tecnm.sistem_gym.domain.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class DemoUserInitializerTest {
    @Test
    void createsBothRolesWithBcryptHashes() {
        var users = mock(UserRepository.class);
        var encoder = new BCryptPasswordEncoder();
        when(users.findByUsername(anyString())).thenReturn(Optional.empty());

        new DemoUserInitializer(users, encoder, "AdminGym2026!", "UserGym2026!")
                .run(new DefaultApplicationArguments());

        var accounts = ArgumentCaptor.forClass(UserAccount.class);
        verify(users, times(2)).save(accounts.capture());
        var saved = accounts.getAllValues();
        assertEquals("ADMIN", saved.get(0).getRole());
        assertEquals("USER", saved.get(1).getRole());
        assertTrue(encoder.matches("AdminGym2026!", saved.get(0).getPasswordHash()));
        assertTrue(encoder.matches("UserGym2026!", saved.get(1).getPasswordHash()));
    }

    @Test
    void doesNotOverwriteExistingAccounts() {
        var users = mock(UserRepository.class);
        when(users.findByUsername(anyString())).thenReturn(Optional.of(new UserAccount()));

        new DemoUserInitializer(users, new BCryptPasswordEncoder(), "unused", "unused")
                .run(new DefaultApplicationArguments());

        verify(users, never()).save(any());
    }
}
