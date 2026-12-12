package pe.edu.unsch.apiestudiantes.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Devuelve los errores de seguridad en el mismo formato JSON que el resto de la API.
 * - 401 Unauthorized: no se envio token, o es invalido / expirado.
 * - 403 Forbidden: el token es valido pero el rol no tiene permiso.
 */
@Component
public class JsonAuthErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        response.setHeader("WWW-Authenticate", "Bearer");
        escribir(response, request, HttpStatus.UNAUTHORIZED,
                "Token ausente, inválido o expirado. Inicie sesión en /api/v1/auth/login");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        escribir(response, request, HttpStatus.FORBIDDEN,
                "No tiene permisos para realizar esta operación");
    }

    private void escribir(HttpServletResponse response, HttpServletRequest request,
                          HttpStatus status, String mensaje) throws IOException {
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String json = """
                {"fecha":"%s","estado":%d,"error":"%s","mensaje":"%s","ruta":"%s","campos":null}"""
                .formatted(LocalDateTime.now(), status.value(), status.getReasonPhrase(),
                        mensaje, request.getRequestURI().replace("\"", ""));
        response.getWriter().write(json);
    }
}
