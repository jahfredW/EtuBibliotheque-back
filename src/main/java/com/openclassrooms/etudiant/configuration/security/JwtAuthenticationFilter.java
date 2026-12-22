package com.openclassrooms.etudiant.configuration.security;

import com.openclassrooms.etudiant.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

// Pas de @Component : le filtre est créé dans SpringSecurityConfig pour ne s'exécuter qu'une fois, dans la chaîne Spring Security
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailService customUserDetailService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // pas d'en-tête "Authorization: Bearer ..." : on laisse passer, Spring Security répondra 401 si la route est protégée
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // on retire le préfixe "Bearer " pour garder le token seul
        String token = header.substring(7);

        try {
            // vérifie la signature et l'expiration, puis lit le login
            String login = jwtService.extractLogin(token);

            if (login != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                // recharge l'utilisateur en base à partir du login du token
                UserDetails user = customUserDetailService.loadUserByUsername(login);

                // on marque la requête comme authentifiée (pas de mot de passe : le token a déjà fait la preuve)
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            // token falsifié, expiré, mal formé ou utilisateur disparu : on n'authentifie pas, la requête finira en 401
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
