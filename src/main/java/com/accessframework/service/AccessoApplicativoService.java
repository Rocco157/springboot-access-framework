package com.accessframework.service;

import com.accessframework.dto.AbilitaAccessoRequest;
import com.accessframework.entity.Anagrafica;
import com.accessframework.entity.TipoUtente;
import com.accessframework.entity.UserProfile;
import com.accessframework.repository.AnagraficaRepository;
import com.accessframework.repository.TipoUtenteRepository;
import com.accessframework.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class AccessoApplicativoService {

    private final AnagraficaRepository anagraficaRepository;
    private final UserProfileRepository userProfileRepository;
    private final TipoUtenteRepository tipoUtenteRepository;
    private final KeycloakUserService keycloakUserService;

    @Transactional
    public UserProfile abilitaAccesso(Long anagraficaId, AbilitaAccessoRequest request) {
        Anagrafica anagrafica = anagraficaRepository.findById(anagraficaId)
                .orElseThrow(() -> new RuntimeException("Anagrafica non trovata"));

        userProfileRepository.findByAnagraficaId(anagraficaId).ifPresent(x -> {
            throw new RuntimeException("UserProfile già esistente");
        });

        TipoUtente tipoUtente = tipoUtenteRepository.findByCodiceAndAttivoTrue(request.getTipoUtenteCodice())
                .orElseThrow(() -> new RuntimeException("TipoUtente non valido"));

        String keycloakUserId = null;
        try {
            keycloakUserId = keycloakUserService.createUser(
                    request.getUsername(),
                    anagrafica.getEmail(),
                    anagrafica.getNome(),
                    anagrafica.getCognome()
            );

            keycloakUserService.assignGroup(keycloakUserId, tipoUtente.getCodice());

            UserProfile userProfile = UserProfile.builder()
                    .anagrafica(anagrafica)
                    .keycloakUserId(keycloakUserId)
                    .username(request.getUsername())
                    .tipoUtente(tipoUtente)
                    .enabled(true)
                    .build();

            return userProfileRepository.save(userProfile);

        } catch (Exception ex) {
            if (keycloakUserId != null) {
                keycloakUserService.deleteUser(keycloakUserId);
            }
            throw new RuntimeException("Abilitazione accesso fallita: " + ex.getMessage());
        }
    }
}