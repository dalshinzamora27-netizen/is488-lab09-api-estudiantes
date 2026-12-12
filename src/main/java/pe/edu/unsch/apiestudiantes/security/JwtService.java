package pe.edu.unsch.apiestudiantes.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Genera tokens JWT firmados para los usuarios autenticados.
 */
@Service
public class JwtService {

    private final JwtEncoder encoder;
    private final String emisor;
    private final long expiracionMinutos;

    public JwtService(JwtEncoder encoder,
                      @Value("${jwt.emisor}") String emisor,
                      @Value("${jwt.expiracion-minutos}") long expiracionMinutos) {
        this.encoder = encoder;
        this.emisor = emisor;
        this.expiracionMinutos = expiracionMinutos;
    }

    /**
     * Crea un token con:
     * iss (emisor), sub (usuario), iat (emitido), exp (expira) y roles.
     */
    public String generarToken(Authentication autenticacion) {
        Instant ahora = Instant.now();
        List<String> roles = obtenerRoles(autenticacion);

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(emisor)
                .subject(autenticacion.getName())
                .issuedAt(ahora)
                .expiresAt(ahora.plus(expiracionMinutos, ChronoUnit.MINUTES))
                .claim("roles", roles)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public List<String> obtenerRoles(Authentication autenticacion) {
        return autenticacion.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .toList();
    }

    public long getExpiracionSegundos() {
        return expiracionMinutos * 60;
    }
}
