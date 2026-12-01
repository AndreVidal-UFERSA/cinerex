package br.edu.ufersa.cinerex.features.auth;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// Cria o primeiro ADMINISTRADOR ao subir o back, somente se ainda não existir nenhum.
@Component
class AdminInicialInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(AdminInicialInitializer.class);

    private final UsuarioRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String senha;
    private final String nome;

    AdminInicialInitializer(UsuarioRepository repository,
                            PasswordEncoder passwordEncoder,
                            @Value("${app.admin.email:}") String email,
                            @Value("${app.admin.senha:}") String senha,
                            @Value("${app.admin.nome:Administrador}") String nome) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.senha = senha;
        this.nome = nome;
    }

    @Override
    public void run(String... args) {
        if (repository.existsByUserRole(UserRole.ADMINISTRADOR)) return;

        if (email.isBlank() || senha.length() < 8) {
            log.warn("Nenhum administrador existe. Defina app.admin.email e app.admin.senha (mín. 8 caracteres) para criar o primeiro.");
            return;
        }

        repository.save(new Usuario(email, passwordEncoder.encode(senha), nome, UserRole.ADMINISTRADOR));
        log.info("Administrador inicial criado: {}", email);
    }
}
