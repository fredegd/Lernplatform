package com.lernplatform.model.user;



import com.lernplatform.model.auth.UserRole;
import com.lernplatform.model.kurs.Kurs;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String vorname;
    private String nachname;
    private String email;
    private UserRole role;
    private LocalDate registrationDate = LocalDate.now();

    @Column(nullable = false)
    private String password;

    @ManyToMany
    @JoinTable(
            name = "anmeldung",
            joinColumns = @JoinColumn(name = "user_profile_id"),
            inverseJoinColumns = @JoinColumn(name = "kurs_id"))
    private Set<Kurs> enrolledKurse = new HashSet<>();



    public UserProfile(String vorname, String nachname, String email, String password, UserRole role) {
        this.setVorname(vorname);
        this.setNachname(nachname);
        this.setEmail(email);
        this.setRole(role);
        this.setPassword(password);
    }
    public UserProfile() {}
}
