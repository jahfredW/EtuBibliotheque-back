package com.openclassrooms.etudiant.service;


import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {

    // clé secrète et durée de validité, lues dans application.yml
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    // génère un token signé pour l'utilisateur authentifié
    public String generateToken(@NonNull UserDetails userDetails) {

        // date de création du token
        Date date = new Date();

        // récupération propre des infos de l'user
        var userName = userDetails.getUsername();

        //utilisation de jwts builder
        return Jwts.builder()
                .subject(userName)
                .issuedAt(date)
                .expiration(new Date(date.getTime() + expirationMs))
                .signWith(getKey())
                .compact();
    }

    // vérifie la signature et la date d'expiration, puis renvoie le login contenu dans le token
    // (lève une JwtException si le token est falsifié, expiré ou mal formé)
    public String extractLogin(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    // décoder le secret et construire la clé (même clé pour signer et pour vérifier)
    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);   // texte Base64 → octets
        return Keys.hmacShaKeyFor(keyBytes);                // octets → clé de signature HMAC
    }

}
