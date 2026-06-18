package br.com.whatservice.domain.auth;

import br.com.whatservice.common.ApiException;
import br.com.whatservice.common.ErrorCode;
import br.com.whatservice.config.JwtProperties;
import br.com.whatservice.domain.usuario.Usuario;
import br.com.whatservice.domain.usuario.UsuarioRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Date;
import java.util.HexFormat;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final JwtProperties jwt;

    public AuthService(UsuarioRepository usuarios, JwtProperties jwt) {
        this.usuarios = usuarios;
        this.jwt = jwt;
    }

    public String login(String nome, String senha) {
        var usuario = usuarios.findByNome(nome)
                .filter(u -> u.getSenha().equals(hash(senha)))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, ErrorCode.ERROR_AUTH_001));
        var now = Instant.now();
        return Jwts.builder()
                .subject(String.valueOf(usuario.getId()))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(jwt.expires())))
                .signWith(Keys.hmacShaKeyFor(jwt.secret().getBytes(StandardCharsets.UTF_8)))
                .compact();
    }

    public Usuario requireUser(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ErrorCode.ERROR_AUTH_002);
        }
        var claims = parse(authorization.substring(7));
        if (claims == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ErrorCode.ERROR_AUTH_003);
        }
        return usuarios.findById(Long.valueOf(claims.getSubject()))
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, ErrorCode.ERROR_AUTH_003));
    }

    private Claims parse(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(Keys.hmacShaKeyFor(jwt.secret().getBytes(StandardCharsets.UTF_8)))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (RuntimeException ex) {
            return null;
        }
    }

    public static String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
