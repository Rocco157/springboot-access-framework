package com.accessframework.service;

import lombok.RequiredArgsConstructor;
import java.util.List;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.stereotype.Service;

import com.accessframework.config.KeycloakProps;

import jakarta.ws.rs.core.Response;



@Service
@RequiredArgsConstructor
public class KeycloakUserService {

    private final Keycloak keycloakAdmin;
    private final KeycloakProps props;

    public String createUser(String username, String email, String nome, String cognome) {
        UserRepresentation user = new UserRepresentation();
        user.setEnabled(true);
        user.setUsername(username);
        user.setEmail(email);
        user.setFirstName(nome);
        user.setLastName(cognome);
        user.setEmailVerified(true);

        Response response = keycloakAdmin.realm(props.getRealm()).users().create(user);
        if (response.getStatus() != 201) {
            throw new RuntimeException("Errore creazione utente Keycloak");
        }

        String location = response.getHeaderString("Location");
        return location.substring(location.lastIndexOf("/") + 1);
    }

    public void assignGroup(String keycloakUserId, String groupName) {
        RealmResource realm = keycloakAdmin.realm(props.getRealm());
        List<GroupRepresentation> groups = realm.groups().groups();
        GroupRepresentation group = groups.stream()
                .filter(g -> g.getName().equals(groupName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Gruppo Keycloak non trovato: " + groupName));

        realm.users().get(keycloakUserId).joinGroup(group.getId());
    }

    public void deleteUser(String keycloakUserId) {
        keycloakAdmin.realm(props.getRealm()).users().delete(keycloakUserId);
    }
}