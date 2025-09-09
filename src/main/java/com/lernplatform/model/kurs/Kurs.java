package com.lernplatform.model.kurs;


import com.lernplatform.model.einheit.Einheit;
import com.lernplatform.model.modul.Modul;
import com.lernplatform.model.user.UserProfile;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Getter
@Setter
public class Kurs {
    @Id
    @GeneratedValue
    private Long id;

    @Column(length = 64, nullable = false)
    private String studiengang;

    @Column(length = 128, nullable = false)
    private String titel;

    @Column(length = 512, nullable = false)
    private String beschreibung;

    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private UserProfile kursLeiter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "modul_id", nullable = false)
    private Modul modul;

    @OneToMany(mappedBy = "kurs", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Einheit> einheiten = new ArrayList<>();

    @ManyToMany(mappedBy = "enrolledKurse")
    private Set<UserProfile> teilnehmende = new HashSet<>();
}
