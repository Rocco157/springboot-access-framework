package com.accessframework.entity;

import jakarta.persistence.*;
import lombok.*;


@Entity
@Table(name = "tipi_utente")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TipoUtente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String codice;
    private String nome;
    private String descrizione;
    private Boolean attivo;
}