
package vn.iotstar.configs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import vn.iotstar.entity.Role;
import vn.iotstar.entity.User;
import vn.iotstar.repository.RoleRepository;
import vn.iotstar.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            RoleRepository roles,
            UserRepository users,
            PasswordEncoder encoder,
            @Value("${ADMIN_EMAIL}") String adminEmail,
            @Value("${ADMIN_PASSWORD}") String adminPassword) {

        return args -> {

            Role userRole = roles.findByNameIgnoreCase("USER")
                    .orElseGet(() -> roles.save(new Role("USER")));

            Role adminRole = roles.findByNameIgnoreCase("ADMIN")
                    .orElseGet(() -> roles.save(new Role("ADMIN")));

            if (!users.existsByEmailIgnoreCase(adminEmail)) {

                User admin = new User();

                admin.setUsername("admin");
                admin.setEmail(adminEmail.toLowerCase());
                admin.setFullName("System Administrator");
                admin.setPassword(encoder.encode(adminPassword));
                admin.setImages("/images/avatar-default.png");
                admin.setRole(adminRole);
                admin.setEnabled(true);

                users.save(admin);
            }

            if (users.findByUsername("user01").isEmpty()) {

                User user = new User();

                user.setUsername("user01");
                user.setEmail("user01@gmail.com");
                user.setPassword(encoder.encode("123456"));
                user.setFullName("Nguyễn Hữu Trung");
                user.setImages("/images/user.png");
                user.setRole(userRole);
                user.setEnabled(true);

                users.save(user);
            }
        };
    }
}
