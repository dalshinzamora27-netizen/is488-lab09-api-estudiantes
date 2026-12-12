package pe.edu.unsch.apiestudiantes.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pe.edu.unsch.apiestudiantes.model.Estudiante;
import pe.edu.unsch.apiestudiantes.service.EstudianteService;

import java.util.List;

/**
 * Endpoints REST del recurso Estudiante. Todos requieren un token JWT.
 * Lectura: roles USER o ADMIN. Escritura: solo ADMIN (ver SecurityConfig).
 */
@RestController
@RequestMapping("/api/v1/estudiantes")
@Tag(name = "Estudiantes", description = "CRUD de estudiantes (requiere token JWT)")
@SecurityRequirement(name = "bearerAuth")
public class EstudianteController {

    private final EstudianteService service;

    public EstudianteController(EstudianteService service) {
        this.service = service;
    }

    // POST: Registrar estudiante
    @PostMapping
    @Operation(summary = "Registrar un estudiante (rol ADMIN)")
    public ResponseEntity<Estudiante> registrar(
            @Valid @RequestBody Estudiante estudiante) {

        Estudiante nuevo = service.registrar(estudiante);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nuevo);
    }

    // GET: Listar estudiantes
    @GetMapping
    @Operation(summary = "Listar todos los estudiantes")
    public ResponseEntity<List<Estudiante>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    // GET: Buscar estudiante por ID
    @GetMapping("/{id}")
    @Operation(summary = "Buscar un estudiante por ID")
    public ResponseEntity<Estudiante> buscar(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    // GET: Buscar estudiantes por carrera (Actividad complementaria 2)
    @GetMapping("/carrera/{carrera}")
    @Operation(summary = "Buscar estudiantes por carrera profesional")
    public ResponseEntity<List<Estudiante>> buscarPorCarrera(
            @PathVariable String carrera) {
        return ResponseEntity.ok(service.buscarPorCarrera(carrera));
    }

    // PUT: Actualizar estudiante
    @PutMapping("/{id}")
    @Operation(summary = "Actualizar un estudiante (rol ADMIN)")
    public ResponseEntity<Estudiante> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Estudiante estudiante) {
        return ResponseEntity.ok(
                service.actualizar(id, estudiante)
        );
    }

    // DELETE: Eliminar estudiante
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar un estudiante (rol ADMIN)")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id) {

        service.eliminar(id);

        return ResponseEntity.noContent().build();
    }
}
