package com.taller.usuarios.dto;

import com.taller.usuarios.model.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CrearUsuarioRequest(
        @NotBlank(message = "El usuario es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9._-]{3,20}$",
                message = "El usuario debe tener 3 a 20 caracteres (letras, números, punto, guion)")
        String usuario,
        @NotBlank(message = "El nombre es obligatorio") String nombre,
        @NotBlank(message = "La clave es obligatoria")
        @Size(min = 4, message = "La clave debe tener al menos 4 caracteres")
        String clave,
        @NotNull(message = "El rol es obligatorio") Rol rol
) {
}
