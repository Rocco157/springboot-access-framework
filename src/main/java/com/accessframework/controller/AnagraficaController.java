package com.accessframework.controller;

import com.accessframework.dto.AbilitaAccessoRequest;
import com.accessframework.entity.Anagrafica;
import com.accessframework.entity.UserProfile;
import com.accessframework.repository.AnagraficaRepository;
import com.accessframework.repository.UserProfileRepository;
import com.accessframework.service.AccessoApplicativoService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/anagrafiche")
@RequiredArgsConstructor
@Tag(name = "Anagrafiche", description = "Gestione anagrafiche e abilitazione accesso applicativo")
public class AnagraficaController {

    private final AnagraficaRepository anagraficaRepository;
    private final AccessoApplicativoService accessoApplicativoService;
    private final UserProfileRepository userProfileRepository;

    @PostMapping
    @Operation(
            summary = "Crea una nuova anagrafica",
            description = "Censisce una persona nel sistema anche senza accesso applicativo",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Anagrafica creata con successo"),
            @ApiResponse(responseCode = "400", description = "Richiesta non valida")
    })
    public Anagrafica create(@RequestBody Anagrafica request) {
        return anagraficaRepository.save(request);
    }

    @GetMapping
    @Operation(
            summary = "Elenca le anagrafiche",
            description = "Restituisce tutte le anagrafiche indicando se è presente un UserProfile associato",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Elenco anagrafiche restituito con successo"),
            @ApiResponse(responseCode = "401", description = "Utente non autenticato"),
            @ApiResponse(responseCode = "403", description = "Accesso negato")
    })
    public List<Map<String, Object>> list() {
        return anagraficaRepository.findAll().stream()
                .map(a -> {
                    boolean hasProfile = userProfileRepository.findByAnagraficaId(a.getId()).isPresent();
                    return Map.<String, Object>of(
                            "id", a.getId(),
                            "nome", a.getNome(),
                            "cognome", a.getCognome(),
                            "email", a.getEmail(),
                            "haUserProfile", hasProfile
                    );
                })
                .toList();
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Dettaglio anagrafica",
            description = "Restituisce il dettaglio dell'anagrafica e lo stato dell'accesso applicativo",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dettaglio anagrafica restituito con successo"),
            @ApiResponse(responseCode = "404", description = "Anagrafica non trovata"),
            @ApiResponse(responseCode = "401", description = "Utente non autenticato"),
            @ApiResponse(responseCode = "403", description = "Accesso negato")
    })
    public Map<String, Object> detail(
            @Parameter(description = "Identificativo dell'anagrafica", example = "1")
            @PathVariable Long id) {

        Anagrafica a = anagraficaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Anagrafica non trovata"));

        Optional<UserProfile> up = userProfileRepository.findByAnagraficaId(id);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("anagrafica", a);
        response.put("accessoAbilitato", up.isPresent());
        response.put("userProfile", up.orElse(null));

        return response;
    }

    @PostMapping("/{id}/abilita-accesso")
    @Operation(
            summary = "Abilita accesso applicativo",
            description = "Crea l'utente su Keycloak, assegna il gruppo coerente con il tipo utente e salva il relativo UserProfile locale",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Accesso applicativo abilitato con successo"),
            @ApiResponse(responseCode = "400", description = "Tipo utente non valido o richiesta non valida"),
            @ApiResponse(responseCode = "404", description = "Anagrafica non trovata"),
            @ApiResponse(responseCode = "409", description = "UserProfile già esistente per l'anagrafica"),
            @ApiResponse(responseCode = "401", description = "Utente non autenticato"),
            @ApiResponse(responseCode = "403", description = "Accesso negato")
    })
    public UserProfile abilita(
            @Parameter(description = "Identificativo dell'anagrafica da abilitare", example = "1")
            @PathVariable Long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Dati necessari per abilitare l'accesso applicativo",
                    required = true,
                    content = @Content(mediaType = "application/json"))
            @RequestBody AbilitaAccessoRequest request) {
        return accessoApplicativoService.abilitaAccesso(id, request);
    }
}