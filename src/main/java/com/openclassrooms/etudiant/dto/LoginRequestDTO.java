package com.openclassrooms.etudiant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
// données de connexion, les deux champs sont obligatoires
public class LoginRequestDTO {
    @NotBlank
    private String login;
    @NotBlank
    private String password;

}
