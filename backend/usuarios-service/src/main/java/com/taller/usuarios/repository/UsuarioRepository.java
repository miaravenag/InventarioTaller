package com.taller.usuarios.repository;

import com.taller.usuarios.model.Rol;
import com.taller.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsuario(String usuario);

    boolean existsByUsuario(String usuario);

    long countByRol(Rol rol);
}
