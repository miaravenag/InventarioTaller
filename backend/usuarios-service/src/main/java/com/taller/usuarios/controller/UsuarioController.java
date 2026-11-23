package com.taller.usuarios.controller;

import com.taller.usuarios.dto.CrearUsuarioRequest;
import com.taller.usuarios.dto.EditarUsuarioRequest;
import com.taller.usuarios.dto.LoginRequest;
import com.taller.usuarios.dto.UsuarioResponse;
import com.taller.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // POST /api/usuarios/login  -> valida usuario y clave
    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    // GET /api/usuarios  -> lista (sin claves)
    @GetMapping
    public List<UsuarioResponse> listar() {
        return service.listar();
    }

    // POST /api/usuarios  -> crea un usuario
    @PostMapping
    public ResponseEntity<UsuarioResponse> crear(@Valid @RequestBody CrearUsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(request));
    }

    // PUT /api/usuarios/{id}  -> edita nombre, rol y (opcional) clave
    @PutMapping("/{id}")
    public UsuarioResponse editar(@PathVariable Long id, @Valid @RequestBody EditarUsuarioRequest request) {
        return service.editar(id, request);
    }

    // DELETE /api/usuarios/{id}  -> elimina
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
