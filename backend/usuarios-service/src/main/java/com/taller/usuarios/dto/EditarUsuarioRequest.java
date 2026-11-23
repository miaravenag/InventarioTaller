package com.taller.usuarios.dto;

import com.taller.usuarios.model.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** El nombre de usuario no se edita. La clave es opcional: si viene vacía, no se cambia. */
public record EditarUsuarioRequest(
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotNull(message = "El rol es obligatorio") Rol rol,
        String clave
) {
}
