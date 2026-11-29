package ru.stepan.yourcinema.user.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "users")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    @Setter
    private String name;

    @Column(nullable = false)
    @Setter
    private String surname;

    @Column(nullable = false, unique = true)
    private String email;

    @Setter
    private String city;

    @Column(nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private Role role = Role.USER;

    @Column(name = "password_hash", nullable = false, length = 60)
    private String passwordHash;

    public User(String name, String surname, String email, String city, String passwordHash) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.city = city;
        this.passwordHash = passwordHash;
    }

}
