package org.adaschool.api.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.adaschool.api.controller.auth.TokenDto;
import org.adaschool.api.data.user.RoleEnum;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class JwtUtil {

    private final JwtConfig config;

    public JwtUtil(JwtConfig config) {
        this.config = config;
    }

    // ---- usado por los tests ----
    public TokenDto generateToken(String username, List<RoleEnum> roles) {
        Date now = new Date();
        Date exp = config.getExpirationDate();

        String token = Jwts.builder()
                .subject(username)
                .claim("roles", roles.stream().map(Enum::name).collect(Collectors.toList()))
                .issuedAt(now)
                .expiration(exp)
                .signWith(config.getSigningKey()) // 0.12.x
                .compact();

        return new TokenDto(token, exp);
    }

    // helpers típicos para el filtro
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, String expectedUsername) {
        return expectedUsername.equals(extractUsername(token)) && !isExpired(token);
    }

    private boolean isExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(config.getSigningKey()) // 0.12.x
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolver.apply(claims);
    }

    // import io.jsonwebtoken.Claims;
// import io.jsonwebtoken.Jwts;

    public Claims extractAndVerifyClaims(String token) {
        // Si el token expiró, JJWT lanzará ExpiredJwtException (runtime),
        // que el test stubea y espera propagar.
        return Jwts.parser()
                .verifyWith(config.getSigningKey()) // <- JwtConfig debe exponer la SecretKey
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

}
