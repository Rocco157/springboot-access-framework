package com.accessframework.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_profiles")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UserProfile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "anagrafica_id", unique = true, nullable = false)
    private Anagrafica anagrafica;

    @Column(unique = true, nullable = false)
    private String keycloakUserId;

    @Column(unique = true, nullable = false)
    private String username;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tipo_utente_id")
    private TipoUtente tipoUtente;
    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
    createdAt = LocalDateTime.now();
    updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
    updatedAt = LocalDateTime.now();
    }
}
