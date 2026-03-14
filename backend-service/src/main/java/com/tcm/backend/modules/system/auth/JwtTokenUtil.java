package com.tcm.backend.modules.system.auth;

import com.tcm.backend.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenUtil {

    private final JwtProperties jwtProperties;

    public JwtTokenUtil(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    public String generateToken(Long userId, String username, String displayName) {
        LocalDateTime expireAt = LocalDateTime.now().plusMinutes(jwtProperties.getExpireMinutes());
        return Jwts.builder()
            .setId(UUID.randomUUID().toString().replace("-", ""))
            .setSubject(String.valueOf(userId))
            .setIssuer(jwtProperties.getIssuer())
            .claim("username", username)
            .claim("displayName", displayName)
            .setIssuedAt(new Date())
            .setExpiration(Timestamp.valueOf(expireAt))
            .signWith(SignatureAlgorithm.HS256, jwtProperties.getSecret())
            .compact();
    }

    public Jws<Claims> parseToken(String token) {
        return Jwts.parser()
            .setSigningKey(jwtProperties.getSecret())
            .parseClaimsJws(token);
    }

    public LocalDateTime getExpireAt(Claims claims) {
        return new Timestamp(claims.getExpiration().getTime()).toLocalDateTime();
    }
}
