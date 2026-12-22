package com.openclassrooms.etudiant.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
// Données de réponse, ne contient que le token
public class LoginResponseDTO {
    private String token;
}
