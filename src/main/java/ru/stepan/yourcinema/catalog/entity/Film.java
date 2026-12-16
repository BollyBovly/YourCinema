package ru.stepan.yourcinema.catalog.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "films")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
public class Film {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    @Setter
    private String title;

    @Column(columnDefinition = "text")
    @Setter
    private String description;

    @Column(name = "duration_minutes", nullable = false)
    @Setter
    private int durationMinutes;

    @Column(name = "cover_key")
    @Setter
    private String coverKey;

    @Column(name = "is_hidden", nullable = false)
    @Setter
    private boolean hidden;

    public Film(String title, String description, int durationMinutes, String coverKey) {
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.coverKey = coverKey;
    }
}
