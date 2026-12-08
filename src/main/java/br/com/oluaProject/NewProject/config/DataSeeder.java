package br.com.oluaProject.NewProject.config;

import br.com.oluaProject.NewProject.entity.AppUser;
import br.com.oluaProject.NewProject.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() == 0) {
            AppUser admin = new AppUser(
                    null,
                    "admin",
                    encoder.encode("admin123"),
                    "ROLE_ADMIN"
            );
            AppUser user = new AppUser(
                    null,
                    "user",
                    encoder.encode("user123"),
                    "ROLE_USER"
            );
            userRepository.saveAll(List.of(admin,user));
        }
    }
}
