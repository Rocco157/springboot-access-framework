package com.accessframework.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tipo_utente_permesso")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TipoUtentePermesso {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tipo_utente_id")
    private TipoUtente tipoUtente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "permesso_id")
    private Permesso permesso;
}
