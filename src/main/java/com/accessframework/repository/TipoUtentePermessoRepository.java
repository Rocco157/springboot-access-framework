package com.accessframework.repository;

import com.accessframework.entity.TipoUtentePermesso;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TipoUtentePermessoRepository extends JpaRepository<TipoUtentePermesso, Long> {
List<TipoUtentePermesso> findByTipoUtenteId(Long tipoUtenteId);
}
