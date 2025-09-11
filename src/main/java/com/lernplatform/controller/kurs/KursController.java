package com.lernplatform.controller.kurs;

import com.lernplatform.model.auth.UserRole;
import com.lernplatform.model.dto.KursForm;
import com.lernplatform.model.kurs.Kurs;
import com.lernplatform.model.modul.Modul;
import com.lernplatform.model.user.UserProfile;
import com.lernplatform.repository.KursRepository;
import com.lernplatform.repository.ModulRepository;
import com.lernplatform.repository.UserProfileRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Slf4j
@Controller
@RequestMapping("/kurse")
public class KursController {

    private final UserProfileRepository userProfileRepository;
    private final KursRepository kursRepository;
    private final ModulRepository modulRepository;

    @Autowired
    public KursController(UserProfileRepository userProfileRepository,
                          KursRepository kursRepository,
                          ModulRepository modulRepository) {
        this.userProfileRepository = userProfileRepository;
        this.kursRepository = kursRepository;
        this.modulRepository = modulRepository;
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ROLE_DOZENT', 'ROLE_ADMIN')")
    public String createKurs(@ModelAttribute("kursForm") @Valid KursForm kursForm,
                             BindingResult bindingResult,
                             @AuthenticationPrincipal String email) {
        UserProfile currentUser = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Benutzer mit der angegebenen E-Mail nicht gefunden.");
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });
        log.info("Kurs-Erstellung gestartet durch Benutzer-ID: {}", currentUser.getId());

        if (bindingResult.hasErrors()) {
            log.warn("Fehler beim Erstellen des Kurses: {}", bindingResult.getAllErrors());
            return "create-kurs";
        }

        UserProfile kursLeiter;
        if (currentUser.getRole() == UserRole.ROLE_ADMIN) {
            kursLeiter = userProfileRepository.findById(kursForm.kursLeiterId())
                    .orElseThrow(() -> {
                        log.error("Kursleiter mit ID {} nicht gefunden.", kursForm.kursLeiterId());
                        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Kursleiter not found");
                    });
        } else {
            kursLeiter = currentUser;
        }

        Modul modul = modulRepository.findById(kursForm.modulId())
                .orElseThrow(() -> {
                    log.error("Modul mit ID {} nicht gefunden.", kursForm.modulId());
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });

        Kurs kurs = new Kurs();
        kurs.setTitel(kursForm.titel());
        kurs.setBeschreibung(kursForm.beschreibung());
        kurs.setCreatedAt(LocalDateTime.now());
        kurs.setKursLeiter(kursLeiter);
        kurs.setModul(modul);

        this.kursRepository.save(kurs);
        log.info("Kurs '{}' erfolgreich erstellt von Benutzer-ID: {}", kurs.getTitel(), currentUser.getId());

        return "redirect:/kurse/alle-kurse";
    }

    @PostMapping("/{kursId}/anmelden")
    @Transactional
    public String registerForKurs(@PathVariable Long kursId,
                                  @AuthenticationPrincipal String email) {
        UserProfile user = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Benutzer mit der angegebenen E-Mail nicht gefunden.");
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });
        log.info("Kursanmeldung gestartet für Kurs-ID: {} durch Benutzer-ID: {}", kursId, user.getId());

        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> {
                    log.error("Kurs mit ID {} nicht gefunden für Anmeldung.", kursId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });

        kurs.getTeilnehmende().add(user);
        user.getEnrolledKurse().add(kurs);
        kursRepository.save(kurs);
        log.info("Benutzer-ID: {} erfolgreich für Kurs '{}' angemeldet", user.getId(), kurs.getTitel());

        return "redirect:/kurse/alle-kurse";
    }

    @PostMapping("/{kursId}/abmelden")
    @Transactional
    public String unregisterFromKurs(@PathVariable Long kursId,
                                     @AuthenticationPrincipal String email) {
        UserProfile user = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Benutzer mit der angegebenen E-Mail nicht gefunden.");
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });
        log.info("Kursabmeldung gestartet für Kurs-ID: {} durch Benutzer-ID: {}", kursId, user.getId());

        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> {
                    log.error("Kurs mit ID {} nicht gefunden für Abmeldung.", kursId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });

        kurs.getTeilnehmende().remove(user);
        user.getEnrolledKurse().remove(kurs);
        kursRepository.save(kurs);
        log.info("Benutzer-ID: {} erfolgreich von Kurs '{}' abgemeldet", user.getId(), kurs.getTitel());

        return "redirect:/kurse/alle-kurse";
    }

    @PostMapping("/{kursId}/remove/{userId}")
    @Transactional
    @PreAuthorize("hasRole('ROLE_ADMIN') or @kursRepository.findById(#kursId).get().getKursLeiter().getEmail() == authentication.name")
    public String removeParticipant(@PathVariable Long kursId, @PathVariable Long userId) {
        log.info("Teilnehmerentfernung gestartet für Kurs-ID: {} und Benutzer-ID: {}", kursId, userId);

        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> {
                    log.error("Kurs mit ID {} nicht gefunden.", kursId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });

        UserProfile user = userProfileRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Benutzer mit ID {} nicht gefunden.", userId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });

        kurs.getTeilnehmende().remove(user);
        user.getEnrolledKurse().remove(kurs);
        kursRepository.save(kurs);
        log.info("Teilnehmer (ID: {}) erfolgreich aus Kurs '{}' entfernt", userId, kurs.getTitel());

        return "redirect:/kurse/meine-kurse";
    }

    @PostMapping("/{kursId}/delete")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @kursRepository.findById(#kursId).get().getKursLeiter().getEmail() == authentication.name")
    public String deleteKurs(@PathVariable Long kursId) {
        log.info("Kurs-Löschung gestartet für Kurs-ID: {}", kursId);

        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> {
                    log.error("Kurs mit ID {} nicht gefunden für Löschung.", kursId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });

        kursRepository.deleteById(kursId);
        log.info("Kurs '{}' (ID: {}) erfolgreich gelöscht", kurs.getTitel(), kursId);

        return "redirect:/kurse/alle-kurse";
    }

    @PostMapping("/{kursId}/edit")
    @PreAuthorize("@kursRepository.findById(#kursId).get().getKursLeiter().getEmail() == authentication.name or hasRole('ROLE_ADMIN')")
    public String updateKurs(@PathVariable Long kursId,
                           @ModelAttribute("kursForm") @Valid KursForm kursForm,
                           BindingResult bindingResult,
                           @AuthenticationPrincipal String email) {
        UserProfile currentUser = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Benutzer mit der angegebenen E-Mail nicht gefunden.");
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });
        log.info("Kurs-Bearbeitung gestartet für Kurs-ID: {} durch Benutzer-ID: {}", kursId, currentUser.getId());

        if (bindingResult.hasErrors()) {
            log.warn("Fehler beim Bearbeiten des Kurses {}: {}", kursId, bindingResult.getAllErrors());
            return "edit-kurs";
        }

        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> {
                    log.error("Kurs mit ID {} nicht gefunden für Bearbeitung.", kursId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });

        Modul modul = modulRepository.findById(kursForm.modulId())
                .orElseThrow(() -> {
                    log.error("Modul mit ID {} nicht gefunden.", kursForm.modulId());
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });

        kurs.setTitel(kursForm.titel());
        kurs.setBeschreibung(kursForm.beschreibung());
        kurs.setModul(modul);

        if (currentUser.getRole() == UserRole.ROLE_ADMIN) {
            UserProfile kursLeiter = userProfileRepository.findById(kursForm.kursLeiterId())
                    .orElseThrow(() -> {
                        log.error("Kursleiter mit ID {} nicht gefunden.", kursForm.kursLeiterId());
                        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Kursleiter not found");
                    });
            kurs.setKursLeiter(kursLeiter);
        }

        kursRepository.save(kurs);
        log.info("Kurs '{}' (ID: {}) erfolgreich bearbeitet", kurs.getTitel(), kursId);

        return "redirect:/kurse/alle-kurse";
    }
}