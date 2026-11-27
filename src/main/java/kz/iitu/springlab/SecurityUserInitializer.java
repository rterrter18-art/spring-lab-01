package kz.iitu.springlab;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityUserInitializer {

    @Bean
    public CommandLineRunner initializeSecurityUsers(
            SecurityUserRepository repository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (repository.findByUsername("student").isEmpty()) {

                SecurityUser student = new SecurityUser(
                        "student",
                        passwordEncoder.encode("student123"),
                        "USER"
                );

                repository.save(student);
                System.out.println("STUDENT USER CREATED");
            }

            if (repository.findByUsername("admin").isEmpty()) {

                SecurityUser admin = new SecurityUser(
                        "admin",
                        passwordEncoder.encode("admin123"),
                        "ADMIN"
                );

                repository.save(admin);
                System.out.println("ADMIN USER CREATED");
            }
        };
    }
}