package pe.edu.unsch.apiestudiantes.security;

import java.util.List;

/**
 * Respuesta del login: el token y sus datos basicos.
 *
 * @param token           JWT que se envia en el header Authorization
 * @param tipo            siempre "Bearer"
 * @param expiraEnSegundos tiempo de vida del token
 * @param usuario         nombre del usuario autenticado
 * @param roles           roles contenidos en el token
 */
public record TokenResponse(
        String token,
        String tipo,
        long expiraEnSegundos,
        String usuario,
        List<String> roles) {
}
