package com.test.test.modul;

import com.test.test.modul.enums.Role;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Builder
@ToString
@AllArgsConstructor
@Table(name = "users")
@RequiredArgsConstructor
public class User {
    @Id
    private UUID id;

    @Column(unique = true)
    private String username;

    private String password;

    @Column(unique = true)
    private String email;

    @Enumerated(EnumType.STRING)
    private Role role;

    @Column(unique = true)
    private String googleId;

    private boolean isActive;

    private Instant createdAt;

    private Instant updatedAt;

    @PrePersist
    private void prePersist() {
        id = UUID.randomUUID();
        updatedAt = createdAt = Instant.now();
        isActive = true;
        role = role == null ? Role.USER : role;
    }

    @PreUpdate
    private void preUpdate() {
        updatedAt = Instant.now();
    }
}
