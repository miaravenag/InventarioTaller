package com.taller.usuarios.service;

import com.taller.usuarios.dto.CrearUsuarioRequest;
import com.taller.usuarios.dto.EditarUsuarioRequest;
import com.taller.usuarios.dto.LoginRequest;
import com.taller.usuarios.dto.UsuarioResponse;
import com.taller.usuarios.exception.ConflictoException;
import com.taller.usuarios.exception.CredencialesInvalidasException;
import com.taller.usuarios.exception.RecursoNoEncontradoException;
import com.taller.usuarios.exception.SolicitudInvalidaException;
import com.taller.usuarios.model.Rol;
import com.taller.usuarios.model.Usuario;
import com.taller.usuarios.repository.UsuarioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UsuarioService {

    private static final int LARGO_MINIMO_CLAVE = 4;

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository repository, PasswordEncoder encoder) {
        this.repository = repository;
        this.encoder = encoder;
    }

    /** Valida usuario y clave. Si algo falla responde 401 sin decir cuál de los dos es incorrecto. */
    public UsuarioResponse login(LoginRequest request) {
        Usuario usuario = repository.findByUsuario(normalizar(request.usuario()))
                .filter(u -> encoder.matches(request.clave(), u.getClaveHash()))
                .orElseThrow(() -> new CredencialesInvalidasException("Usuario o contraseña incorrectos"));
        return UsuarioResponse.de(usuario);
    }

    public List<UsuarioResponse> listar() {
        return repository.findAll(Sort.by("usuario")).stream().map(UsuarioResponse::de).toList();
    }

    @Transactional
    public UsuarioResponse crear(CrearUsuarioRequest request) {
        String nombreUsuario = normalizar(request.usuario());
        if (repository.existsByUsuario(nombreUsuario)) {
            throw new ConflictoException("Ya existe el usuario " + nombreUsuario);
        }
        Usuario usuario = new Usuario();
        usuario.setUsuario(nombreUsuario);
        usuario.setNombre(request.nombre().trim());
        usuario.setClaveHash(encoder.encode(request.clave()));
        usuario.setRol(request.rol());
        return UsuarioResponse.de(repository.save(usuario));
    }

    @Transactional
    public UsuarioResponse editar(Long id, EditarUsuarioRequest request) {
        Usuario usuario = obtener(id);

        // Regla: siempre debe quedar al menos un administrador
        if (usuario.getRol() == Rol.ADMIN && request.rol() != Rol.ADMIN && esUltimoAdmin()) {
            throw new ConflictoException("Debe existir al menos un administrador");
        }

        usuario.setNombre(request.nombre().trim());
        usuario.setRol(request.rol());

        // La clave solo se cambia si viene informada
        if (request.clave() != null && !request.clave().isBlank()) {
            if (request.clave().length() < LARGO_MINIMO_CLAVE) {
                throw new SolicitudInvalidaException("La clave debe tener al menos " + LARGO_MINIMO_CLAVE + " caracteres");
            }
            usuario.setClaveHash(encoder.encode(request.clave()));
        }
        return UsuarioResponse.de(repository.save(usuario));
    }

    @Transactional
    public void eliminar(Long id) {
        Usuario usuario = obtener(id);
        if (usuario.getRol() == Rol.ADMIN && esUltimoAdmin()) {
            throw new ConflictoException("No se puede eliminar al último administrador");
        }
        repository.delete(usuario);
    }

    private boolean esUltimoAdmin() {
        return repository.countByRol(Rol.ADMIN) <= 1;
    }

    private Usuario obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
    }

    private String normalizar(String usuario) {
        return usuario == null ? "" : usuario.trim().toLowerCase();
    }
}
