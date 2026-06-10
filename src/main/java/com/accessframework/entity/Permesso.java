package com.accessframework.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "permessi")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Permesso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    private Long id;
    @Column(unique = true, nullable = false)
    private String codice;
    private String descrizione;
    private String area;
    private Boolean attivo;
}