package tn.epi.olivecoop.auth.dto;

import jakarta.validation.constraints.NotBlank;

/** Identifiants envoyés pour se connecter (sign in). */
public record SigninRequest(@NotBlank String username, @NotBlank String password) {
}
