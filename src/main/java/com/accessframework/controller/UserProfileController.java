package com.accessframework.controller;

import com.accessframework.entity.UserProfile;
import com.accessframework.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/user-profiles")
@RequiredArgsConstructor
@Tag(name = "User Profile", description = "Recupero del profilo applicativo dell'utente autenticato")
public class UserProfileController {

    private final UserProfileRepository userProfileRepository;

    @GetMapping("/me")
    @Operation(
            summary = "Recupera il profilo dell'utente autenticato",
            description = "Restituisce il UserProfile locale associato al subject del token Keycloak",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "UserProfile restituito con successo"),
            @ApiResponse(responseCode = "401", description = "Utente non autenticato"),
            @ApiResponse(responseCode = "403", description = "Accesso negato"),
            @ApiResponse(responseCode = "404", description = "Nessun UserProfile locale associato all'utente autenticato")
    })
    public UserProfile me(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {
        return userProfileRepository.findByKeycloakUserId(jwt.getSubject())
                .orElseThrow(() -> new RuntimeException("Nessun UserProfile locale"));
    }
}