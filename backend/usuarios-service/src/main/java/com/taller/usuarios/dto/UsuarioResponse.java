package com.taller.usuarios.dto;

import com.taller.usuarios.model.Rol;
import com.taller.usuarios.model.Usuario;

/** Lo que se envía a la app: NUNCA incluye la clave ni su hash. */
public record UsuarioResponse(Long id, String usuario, String nombre, Rol rol) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getUsuario(), u.getNombre(), u.getRol());
    }
}
