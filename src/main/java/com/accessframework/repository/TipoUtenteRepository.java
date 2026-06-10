package com.accessframework.repository;

import com.accessframework.entity.TipoUtente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TipoUtenteRepository extends JpaRepository<TipoUtente, Long> {
Optional<TipoUtente> findByCodiceAndAttivoTrue(String codice);
}
