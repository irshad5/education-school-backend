package com.edumanage.config;

import com.edumanage.auth.AppUser;
import com.edumanage.auth.AppUserRepository;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

@Configuration
public class SeedDataConfig {

    @Bean
    CommandLineRunner seedDemoTenant(
            JdbcTemplate jdbc,
            AppUserRepository users,
            PasswordEncoder encoder,
            @Value("${app.seed.enabled:true}") boolean enabled) {
        return args -> {
            if (!enabled) {
                return;
            }
            seed(jdbc, users, encoder);
        };
    }

    @Transactional
    protected void seed(JdbcTemplate jdbc, AppUserRepository users, PasswordEncoder encoder) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM tenants WHERE code = ? OR slug = ?",
                Integer.class,
                "DEMO-SCHOOL",
                "demo-school"
        );
        if (count != null && count > 0) {
            return;
        }

        UUID tenantId = UUID.randomUUID();

        jdbc.update(
                "INSERT INTO tenants (id, name, code, slug) VALUES (?, ?, ?, ?)",
                tenantId,
                "Demo School",
                "DEMO-SCHOOL",
                "demo-school"
        );

        // Keep schools table in sync for modules/entities referencing schools(id)
        jdbc.update(
                "INSERT INTO schools (id, name, slug) VALUES (?, ?, ?) ON CONFLICT (id) DO NOTHING",
                tenantId,
                "Demo School",
                "demo-school"
        );

        users.save(AppUser.create(
                tenantId,
                "School Administrator",
                "admin@demo-school.test",
                encoder.encode("ChangeMe123!"),
                "SCHOOL_ADMIN"
        ));
    }
}