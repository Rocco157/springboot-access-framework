package com.accessframework.service;

import com.accessframework.entity.UserProfile;
import com.accessframework.repository.TipoUtentePermessoRepository;
import com.accessframework.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class PermissionService {

    private final UserProfileRepository userProfileRepository;
    private final TipoUtentePermessoRepository tipoUtentePermessoRepository;

    public List<String> getPermessiUtente(String keycloakUserId) {
        UserProfile profile = userProfileRepository.findByKeycloakUserId(keycloakUserId)
                .orElseThrow(() -> new RuntimeException("Nessun UserProfile locale associato"));

        return tipoUtentePermessoRepository.findByTipoUtenteId(profile.getTipoUtente().getId())
                .stream()
                .map(x -> x.getPermesso().getCodice())
                .toList();
    }

    public boolean hasPermission(String keycloakUserId, String permesso) {
        return getPermessiUtente(keycloakUserId).contains(permesso);
    }
}