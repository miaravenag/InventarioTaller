package com.taller.usuarios.config;

import com.taller.usuarios.model.Rol;
import com.taller.usuarios.model.Usuario;
import com.taller.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Al iniciar, si no hay usuarios, crea el administrador inicial: admin / taller2026. */
@Component
public class DataLoader implements CommandLineRunner {

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;

    public DataLoader(UsuarioRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            Usuario admin = new Usuario();
            admin.setUsuario("admin");
            admin.setNombre("Administrador");
            admin.setClaveHash(encoder.encode("taller2026"));
            admin.setRol(Rol.ADMIN);
            repository.save(admin);
        }
    }
}
