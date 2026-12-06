package com.tienda.tienda.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRegistrationForm(

        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Size(max = 255, message = "El nombre de usuario no puede superar los 255 caracteres")
        String username,

        @NotBlank(message = "El correo electrónico es obligatorio")
        @Email(message = "El correo electrónico no es válido")
        @Size(max = 255, message = "El correo electrónico no puede superar los 255 caracteres")
        String email,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 18, message = "La contraseña debe tener entre 6 y 18 caracteres")
        String password

) {
}