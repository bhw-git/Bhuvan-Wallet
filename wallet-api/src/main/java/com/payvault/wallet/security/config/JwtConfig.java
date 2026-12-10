package com.payvault.wallet.security.config;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Slf4j
@Configuration
public class JwtConfig{
    @Bean
    public SecretKey jwtSecretKey(@Value("${payvault.security.jwt.secret}") String encodedSecret){
        log.debug("JWT secret configured: {}", encodedSecret != null && !encodedSecret.isBlank());
        byte[] keyBytes;
        try{
            keyBytes = Base64.getDecoder().decode(encodedSecret);
        } catch(IllegalArgumentException e){
            throw new IllegalStateException("JWT secret must be a valid Base64 value", e);
        }

        if(keyBytes.length < 32){
            throw new IllegalStateException("JWT secret must decode to atleast 32 bytes");
        }

        return new SecretKeySpec(keyBytes, "HmacSHA256");

    }
    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey){
        return NimbusJwtEncoder
                .withSecretKey(jwtSecretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey){
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("payvault"));
        return decoder;
    }
}
