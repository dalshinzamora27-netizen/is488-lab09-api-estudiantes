package pe.edu.unsch.apiestudiantes.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unsch.apiestudiantes.security.JwtService;
import pe.edu.unsch.apiestudiantes.security.LoginRequest;
import pe.edu.unsch.apiestudiantes.security.TokenResponse;

/**
 * Endpoint publico de autenticacion: entrega un token JWT a cambio de usuario y contrasena.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Obtención del token JWT")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    // POST: Iniciar sesion y obtener token
    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión y obtener un token JWT")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        // Lanza BadCredentialsException (-> 401) si las credenciales son incorrectas
        Authentication autenticacion = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        String token = jwtService.generarToken(autenticacion);

        return ResponseEntity.ok(new TokenResponse(
                token,
                "Bearer",
                jwtService.getExpiracionSegundos(),
                autenticacion.getName(),
                jwtService.obtenerRoles(autenticacion)));
    }
}
