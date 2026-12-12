package pe.edu.unsch.apiestudiantes.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unsch.apiestudiantes.exception.RecursoDuplicadoException;
import pe.edu.unsch.apiestudiantes.exception.RecursoNoEncontradoException;
import pe.edu.unsch.apiestudiantes.model.EstadoEstudiante;
import pe.edu.unsch.apiestudiantes.model.Estudiante;
import pe.edu.unsch.apiestudiantes.repository.EstudianteRepository;

import java.util.List;

/**
 * Logica de negocio de estudiantes. Intermediario entre Controller y Repository.
 */
@Service
public class EstudianteService {

    private final EstudianteRepository repository;

    public EstudianteService(EstudianteRepository repository) {
        this.repository = repository;
    }

    // Registrar estudiante
    @Transactional
    public Estudiante registrar(Estudiante estudiante) {
        if (repository.existsByCorreo(estudiante.getCorreo())) {
            throw new RecursoDuplicadoException(
                    "Ya existe un estudiante con el correo: " + estudiante.getCorreo());
        }
        estudiante.setId(null); // el id siempre lo genera la base de datos
        if (estudiante.getEstado() == null) {
            estudiante.setEstado(EstadoEstudiante.ACTIVO);
        }
        return repository.save(estudiante);
    }

    // Listar todos los estudiantes
    @Transactional(readOnly = true)
    public List<Estudiante> listar() {
        return repository.findAll();
    }

    // Buscar estudiante por ID (404 si no existe)
    @Transactional(readOnly = true)
    public Estudiante buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Estudiante no encontrado con ID: " + id));
    }

    // Actividad complementaria 2: buscar por carrera
    @Transactional(readOnly = true)
    public List<Estudiante> buscarPorCarrera(String carrera) {
        return repository.findByCarreraIgnoreCase(carrera.trim());
    }

    // Actualizar estudiante
    @Transactional
    public Estudiante actualizar(Long id, Estudiante datos) {
        Estudiante estudiante = buscarPorId(id);

        if (repository.existsByCorreoAndIdNot(datos.getCorreo(), id)) {
            throw new RecursoDuplicadoException(
                    "El correo " + datos.getCorreo() + " ya pertenece a otro estudiante");
        }

        estudiante.setNombres(datos.getNombres());
        estudiante.setApellidos(datos.getApellidos());
        estudiante.setCorreo(datos.getCorreo());
        estudiante.setCarrera(datos.getCarrera());
        estudiante.setCodigoUniversitario(datos.getCodigoUniversitario());
        estudiante.setCicloAcademico(datos.getCicloAcademico());
        if (datos.getEstado() != null) {
            estudiante.setEstado(datos.getEstado());
        }

        return repository.save(estudiante);
    }

    // Eliminar estudiante
    @Transactional
    public void eliminar(Long id) {
        Estudiante estudiante = buscarPorId(id);
        repository.delete(estudiante);
    }
}
