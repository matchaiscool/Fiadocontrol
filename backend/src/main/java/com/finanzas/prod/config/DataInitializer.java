package com.finanzas.prod.config;

import com.finanzas.prod.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${DEMO_PASSWORD:123456}")
    private String demoPassword;

    @Override
    public void run(String... args) {
        List<String> demoEmails = List.of(
                "admin@fiadocontrol.com",
                "tienda@fiadocontrol.com",
                "juan.perez@correo.com",
                "maria.lopez@correo.com",
                "carlos.ramirez@correo.com"
        );
        for (String email : demoEmails) {
            usuarioRepository.findByEmail(email).ifPresent(u -> {
                if (!passwordEncoder.matches(demoPassword, u.getPasswordHash())) {
                    u.setPasswordHash(passwordEncoder.encode(demoPassword));
                    usuarioRepository.save(u);
                }
            });
        }
    }
}
