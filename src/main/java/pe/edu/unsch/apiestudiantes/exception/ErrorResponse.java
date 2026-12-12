package pe.edu.unsch.apiestudiantes.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Formato uniforme de las respuestas de error de la API.
 *
 * @param fecha   momento en que ocurrio el error
 * @param estado  codigo HTTP
 * @param error   descripcion corta del codigo HTTP
 * @param mensaje explicacion comprensible para el cliente
 * @param ruta    endpoint solicitado
 * @param campos  errores de validacion por campo (puede ser null)
 */
public record ErrorResponse(
        LocalDateTime fecha,
        int estado,
        String error,
        String mensaje,
        String ruta,
        Map<String, String> campos) {
}
