package com.openclassrooms.etudiant.service;


import io.jsonwebtoken.Jwts;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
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

        // décoder le secret et construire la clé
        byte[] keyBytes = Decoders.BASE64.decode(secret);   // texte Base64 → octets
        SecretKey key = Keys.hmacShaKeyFor(keyBytes);       // octets → clé de signature HMAC

        //utilisation de jwts builder
        return Jwts.builder()
                .subject(userName)
                .issuedAt(date)
                .expiration(new Date(date.getTime() + expirationMs))
                .signWith(key)
                .compact();
    }

}
