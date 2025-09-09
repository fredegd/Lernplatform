package com.lernplatform.model.modul;

import com.lernplatform.model.kurs.Kurs;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
public class Modul {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 128, nullable = false)
    private String titel;

    @Column(length = 512)
    private String beschreibung;

    @OneToMany(mappedBy = "modul", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Kurs> kurse = new HashSet<>();
}
