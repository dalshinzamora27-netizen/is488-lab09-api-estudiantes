package pe.edu.unsch.apiestudiantes.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unsch.apiestudiantes.model.Estudiante;

import java.util.List;

/**
 * Acceso a datos de estudiantes. Spring Data JPA genera la implementacion.
 */
public interface EstudianteRepository extends JpaRepository<Estudiante, Long> {

    // Actividad complementaria 2: buscar por carrera (sin distinguir mayusculas)
    List<Estudiante> findByCarreraIgnoreCase(String carrera);

    boolean existsByCorreo(String correo);

    boolean existsByCorreoAndIdNot(String correo, Long id);
}
