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
    private String studiengang;
    private Long matrikelNummer;
    private UserRole role;
    private LocalDate registrationDate = LocalDate.now();

    @ManyToMany
    @JoinTable(
            name = "anmeldung",
            joinColumns = @JoinColumn(name = "user_profile_id"),
            inverseJoinColumns = @JoinColumn(name = "kurs_id"))
    private Set<Kurs> enrolledKurse = new HashSet<>();

    @Column(nullable = false)
    private String password;

    public UserProfile() {}

    public UserProfile(String vorname, String nachname, String email, String password, Long matrikelNummer,
                          UserRole role) {
        this.setVorname(vorname);
        this.setNachname(nachname);
        this.setEmail(email);
        this.setPassword(password);
        this.setMatrikelNummer(matrikelNummer);
        this.setRole(role);
    }



    public UserProfile(String vorname, String nachname, String email, String password, Long matrikelNummer,
                      UserRole role, String studiengang) {
        this.setVorname(vorname);
        this.setNachname(nachname);
        this.setEmail(email);
        this.setPassword(password);
        this.setRole(role);
        this.setMatrikelNummer(matrikelNummer);
        if (role == UserRole.ROLE_STUDENT) {
            this.studiengang = studiengang;
        }
    }


//diese getter und setter überschreiben die von Lombok generierten Methoden
//und stellen sicher, dass nur Studenten einen Studiengang zugewiesen bekommen können
    public String getStudiengang() {
        if (this.role == UserRole.ROLE_STUDENT) {
            return studiengang;
        }
        return null;
    }

    public void setStudiengang(String studiengang) {
        if (this.role == UserRole.ROLE_STUDENT) {
            this.studiengang = studiengang;
        }else{
            this.studiengang = null;
        }
    }
}
