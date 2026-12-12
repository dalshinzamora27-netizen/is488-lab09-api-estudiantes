package pe.edu.unsch.apiestudiantes.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Entidad que representa a un estudiante de la universidad.
 */
@Entity
@Table(name = "estudiantes")
public class Estudiante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Los nombres son obligatorios")
    private String nombres;

    @NotBlank(message = "Los apellidos son obligatorios")
    private String apellidos;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Column(unique = true)
    private String correo;

    @NotBlank(message = "La carrera es obligatoria")
    private String carrera;

    // ----- Actividad complementaria 1: nuevos atributos -----

    @Size(max = 20, message = "El código universitario no debe superar 20 caracteres")
    @Column(unique = true)
    private String codigoUniversitario;

    @Min(value = 1, message = "El ciclo académico mínimo es 1")
    @Max(value = 12, message = "El ciclo académico máximo es 12")
    private Integer cicloAcademico;

    @Enumerated(EnumType.STRING)
    private EstadoEstudiante estado = EstadoEstudiante.ACTIVO;

    public Estudiante() {
    }

    public Estudiante(String nombres, String apellidos,
                      String correo, String carrera) {
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.correo = correo;
        this.carrera = carrera;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public String getCodigoUniversitario() {
        return codigoUniversitario;
    }

    public void setCodigoUniversitario(String codigoUniversitario) {
        this.codigoUniversitario = codigoUniversitario;
    }

    public Integer getCicloAcademico() {
        return cicloAcademico;
    }

    public void setCicloAcademico(Integer cicloAcademico) {
        this.cicloAcademico = cicloAcademico;
    }

    public EstadoEstudiante getEstado() {
        return estado;
    }

    public void setEstado(EstadoEstudiante estado) {
        this.estado = estado;
    }
}
