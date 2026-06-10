package com.accessframework.config;

import com.accessframework.entity.Permesso;
import com.accessframework.entity.TipoUtente;
import com.accessframework.entity.TipoUtentePermesso;
import com.accessframework.repository.PermessoRepository;
import com.accessframework.repository.TipoUtentePermessoRepository;
import com.accessframework.repository.TipoUtenteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final TipoUtenteRepository tipoUtenteRepository;
    private final PermessoRepository permessoRepository;
    private final TipoUtentePermessoRepository tipoUtentePermessoRepository;

    @Override
    public void run(String... args) {
        TipoUtente admin = saveTipo("ADMIN", "Admin", "Amministratore");
        TipoUtente moderatore = saveTipo("MODERATORE", "Moderatore", "Moderatore");
        TipoUtente utente = saveTipo("UTENTE", "Utente", "Utente base");

        Permesso p1 = savePerm("ADMIN_REPORT_READ", "Lettura report admin", "ADMIN");
        Permesso p2 = savePerm("MODERATION_PENDING_READ", "Lettura moderazione pending", "MODERATION");
        Permesso p3 = savePerm("USER_PROFILE_READ", "Lettura profilo utente", "PROFILE");
        Permesso p4 = savePerm("PERMISSIONS_READ", "Lettura permessi effettivi", "PROFILE");

        bind(admin, p1); bind(admin, p2); bind(admin, p3); bind(admin, p4);
        bind(moderatore, p2); bind(moderatore, p3); bind(moderatore, p4);
        bind(utente, p3); bind(utente, p4);
    }

    private TipoUtente saveTipo(String codice, String nome, String descrizione) {
        return tipoUtenteRepository.findByCodiceAndAttivoTrue(codice)
                .orElseGet(() -> tipoUtenteRepository.save(
                        TipoUtente.builder().codice(codice).nome(nome).descrizione(descrizione).attivo(true).build()
                ));
    }

    private Permesso savePerm(String codice, String descrizione, String area) {
        return permessoRepository.findAll().stream()
                .filter(p -> p.getCodice().equals(codice))
                .findFirst()
                .orElseGet(() -> permessoRepository.save(
                        Permesso.builder().codice(codice).descrizione(descrizione).area(area).attivo(true).build()
                ));
    }

    private void bind(TipoUtente t, Permesso p) {
        boolean exists = tipoUtentePermessoRepository.findByTipoUtenteId(t.getId())
                .stream().anyMatch(x -> x.getPermesso().getId().equals(p.getId()));
        if (!exists) {
            tipoUtentePermessoRepository.save(
                    TipoUtentePermesso.builder().tipoUtente(t).permesso(p).build()
            );
        }
    }
}