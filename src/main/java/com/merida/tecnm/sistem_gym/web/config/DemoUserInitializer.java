package com.merida.tecnm.sistem_gym.web.config;

import com.merida.tecnm.sistem_gym.domain.UserAccount;
import com.merida.tecnm.sistem_gym.domain.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("local")
public class DemoUserInitializer implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final String adminPassword;
    private final String userPassword;

    public DemoUserInitializer(UserRepository users, PasswordEncoder encoder,
            @Value("${DEMO_ADMIN_PASSWORD:AdminGym2026!}") String adminPassword,
            @Value("${DEMO_USER_PASSWORD:UserGym2026!}") String userPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminPassword = adminPassword;
        this.userPassword = userPassword;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        createIfMissing("admin", "ADMIN", adminPassword);
        createIfMissing("user", "USER", userPassword);
    }

    private void createIfMissing(String username, String role, String password) {
        if (users.findByUsername(username).isEmpty()) {
            var user = new UserAccount();
            user.setUsername(username);
            user.setPasswordHash(encoder.encode(password));
            user.setRole(role);
            user.setActive(true);
            users.save(user);
        }
    }
}
