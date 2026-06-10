package com.accessframework.controller;

import com.accessframework.service.PermissionService;
import lombok.RequiredArgsConstructor;

import java.util.List;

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
@RequestMapping("/permissions")
@RequiredArgsConstructor
@Tag(name = "Permessi", description = "Recupero dei permessi applicativi dell'utente autenticato")
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping("/me")
    @Operation(
            summary = "Recupera i permessi dell'utente autenticato",
            description = "Restituisce i permessi effettivi associati all'utente autenticato risolti dal modello applicativo locale",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Permessi restituiti con successo"),
            @ApiResponse(responseCode = "401", description = "Utente non autenticato"),
            @ApiResponse(responseCode = "403", description = "Accesso negato"),
            @ApiResponse(responseCode = "404", description = "UserProfile non trovato per l'utente autenticato")
    })
    public List<String> myPermissions(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {
        return permissionService.getPermessiUtente(jwt.getSubject());
    }
}