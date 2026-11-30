package cl.duoc.syncpass.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * Autorregistro público de un Asistente. No acepta roles: el servidor fija
 * {@code Asistente} para que nadie se cree Coordinador desde el login.
 */
@Data
public class RegistroPublicoRequest {

    @NotBlank(message = "es obligatorio")
    @Size(max = 120, message = "no puede superar 120 caracteres")
    private String nombre;

    @NotBlank(message = "es obligatorio")
    @Email(message = "debe ser un email válido")
    @Size(max = 255, message = "no puede superar 255 caracteres")
    private String email;

    @NotBlank(message = "es obligatorio")
    @Size(min = 8, max = 72, message = "debe tener entre 8 y 72 caracteres")
    private String password;
}
