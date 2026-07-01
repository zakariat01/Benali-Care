package com.benali.clinic;

import com.benali.clinic.model.Role;
import com.benali.clinic.model.User;
import com.benali.clinic.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class UserDataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserDataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        syncUser("Noureddine", "Noure.1424", Role.ADMIN);
        removeDefaultAdminIfPresent();
        removeDefaultSecretaryIfPresent();
    }

    private void syncUser(String username, String password, Role role) {
        userRepository.findByUsername(username).ifPresentOrElse(user -> {
            boolean changed = false;
            if (!passwordEncoder.matches(password, user.getPassword())) {
                user.setPassword(passwordEncoder.encode(password));
                changed = true;
            }
            if (user.getRole() != role) {
                user.setRole(role);
                changed = true;
            }
            if (changed) {
                userRepository.save(user);
            }
        }, () -> userRepository.save(User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(role)
                .build()));
    }

    private void removeDefaultAdminIfPresent() {
        userRepository.findByUsername("admin")
                .filter(user -> user.getRole() == Role.ADMIN)
                .filter(user -> passwordEncoder.matches("admin123", user.getPassword()))
                .ifPresent(userRepository::delete);
    }

    private void removeDefaultSecretaryIfPresent() {
        userRepository.findByUsername("secretaire")
                .filter(user -> user.getRole() == Role.SECRETAIRE)
                .filter(user -> passwordEncoder.matches("secret123", user.getPassword()))
                .ifPresent(userRepository::delete);
    }
}
