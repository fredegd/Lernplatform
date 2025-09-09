package com.lernplatform.model.einheit;


import com.lernplatform.model.kurs.Kurs;
import com.lernplatform.model.user.UserProfile;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Einheit {

    @Id
    @GeneratedValue
    private Long id;
    private String titel;
    private String einheitInhalt;
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    private Kurs kurs;
}
