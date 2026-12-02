package com.finanzas.prod.config;

import com.finanzas.prod.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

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
                if (!passwordEncoder.matches("123456", u.getPasswordHash())) {
                    u.setPasswordHash(passwordEncoder.encode("123456"));
                    usuarioRepository.save(u);
                }
            });
        }
    }
}
