package com.portfolio.api.Security;

import java.nio.charset.StandardCharsets;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Lee la clave que firma los JWT (propiedad jwt.secret, que sale de la
 * variable de entorno JWT_SECRET) y se la pasa a TokenUtils.
 * Si falta o es corta, la aplicación no arranca, en vez de fallar
 * recién en el primer login.
 */
@Component
public class JwtSecretConfig {

    // HS256 necesita una clave de al menos 256 bits (32 bytes).
    private static final int MIN_BYTES = 32;

    @Value("${jwt.secret:}")
    private String secret;

    @PostConstruct
    void init() {
        if (secret == null || secret.trim().isEmpty()) {
            throw new IllegalStateException(
                    "Falta la variable de entorno JWT_SECRET. Ver README.md.");
        }
        if (secret.getBytes(StandardCharsets.UTF_8).length < MIN_BYTES) {
            throw new IllegalStateException(
                    "JWT_SECRET es muy corta: tiene que tener al menos " + MIN_BYTES + " caracteres.");
        }
        TokenUtils.setSecret(secret);
    }
}
