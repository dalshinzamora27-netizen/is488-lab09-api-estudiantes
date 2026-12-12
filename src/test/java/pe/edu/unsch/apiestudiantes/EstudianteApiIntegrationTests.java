package pe.edu.unsch.apiestudiantes;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integracion de la API: seguridad JWT, CRUD, validaciones y errores.
 */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
class EstudianteApiIntegrationTests {

    private static final String URL = "/api/v1/estudiantes";

    private static final String JUAN = """
            {"nombres":"Juan Carlos","apellidos":"Perez Gomez",
             "correo":"juan.perez@unsch.edu.pe","carrera":"Ingenieria de Sistemas"}""";

    @Autowired
    private WebApplicationContext context;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private String login(String usuario, String clave) throws Exception {
        String body = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(usuario, clave)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(body, "$.token");
    }

    // ---------- Seguridad ----------

    @Test
    void loginCorrectoDevuelveToken() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.roles", hasSize(2)));
    }

    @Test
    void loginIncorrectoDevuelve401() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").value("Usuario o contraseña incorrectos"));
    }

    @Test
    void sinTokenDevuelve401() throws Exception {
        mvc.perform(get(URL)).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenFalsoDevuelve401() throws Exception {
        mvc.perform(get(URL).header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioSoloLecturaNoPuedeRegistrar() throws Exception {
        String token = login("usuario", "usuario123");
        mvc.perform(get(URL).header("Authorization", token)).andExpect(status().isOk());
        mvc.perform(post(URL).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(JUAN))
                .andExpect(status().isForbidden());
    }

    // ---------- CRUD (pruebas 1 a 5 de la guia) ----------

    @Test
    void crudCompletoConAdmin() throws Exception {
        String token = login("admin", "admin123");

        // 1. POST -> 201
        mvc.perform(post(URL).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(JUAN))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.estado").value("ACTIVO"));

        // 2. GET lista -> 200
        mvc.perform(get(URL).header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // 3. GET por id -> 200
        mvc.perform(get(URL + "/1").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("juan.perez@unsch.edu.pe"));

        // Actividad 2: GET por carrera -> 200
        mvc.perform(get(URL + "/carrera/Ingenieria de Sistemas").header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // 4. PUT -> 200
        mvc.perform(put(URL + "/1").header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JUAN.replace("juan.perez@", "juan.actualizado@")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correo").value("juan.actualizado@unsch.edu.pe"));

        // 5. DELETE -> 204
        mvc.perform(delete(URL + "/1").header("Authorization", token))
                .andExpect(status().isNoContent());
    }

    // ---------- Pruebas negativas (paso 13) ----------

    @Test
    void estudianteInexistenteDevuelve404() throws Exception {
        String token = login("admin", "admin123");
        mvc.perform(get(URL + "/999").header("Authorization", token))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").value("Estudiante no encontrado con ID: 999"));
    }

    @Test
    void nombresVaciosDevuelve400() throws Exception {
        String token = login("admin", "admin123");
        mvc.perform(post(URL).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JUAN.replace("\"Juan Carlos\"", "\"\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nombres").value("Los nombres son obligatorios"));
    }

    @Test
    void correoInvalidoDevuelve400() throws Exception {
        String token = login("admin", "admin123");
        mvc.perform(post(URL).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JUAN.replace("juan.perez@unsch.edu.pe", "correo_incorrecto")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.correo").value("El correo no tiene un formato válido"));
    }

    @Test
    void correoDuplicadoDevuelve409() throws Exception {
        String token = login("admin", "admin123");
        mvc.perform(post(URL).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(JUAN))
                .andExpect(status().isCreated());
        mvc.perform(post(URL).header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON).content(JUAN))
                .andExpect(status().isConflict());
    }
}
