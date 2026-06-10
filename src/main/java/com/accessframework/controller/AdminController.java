package com.accessframework.controller;

import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/admin")
@Tag(name = "Admin", description = "Endpoint amministrativi protetti da permessi applicativi")
public class AdminController {

    @GetMapping("/report")
    @PreAuthorize("@permChecker.hasPermission(authentication.principal, 'ADMIN_REPORT_READ')")
    @Operation(
            summary = "Recupera report amministrativo",
            description = "Restituisce un contenuto amministrativo accessibile solo agli utenti con permesso ADMIN_REPORT_READ",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Report amministrativo restituito con successo"),
            @ApiResponse(responseCode = "401", description = "Utente non autenticato"),
            @ApiResponse(responseCode = "403", description = "Accesso negato: permesso ADMIN_REPORT_READ mancante")
    })
    public Map<String, String> report() {
        return Map.of("message", "Report amministrativo visibile");
    }
}