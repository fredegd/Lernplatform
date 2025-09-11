package com.lernplatform.controller.modul;

import com.lernplatform.model.dto.ModulForm;
import com.lernplatform.model.modul.Modul;
import com.lernplatform.model.user.UserProfile;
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
@RequestMapping("/module")
public class ModulController {

    private final UserProfileRepository userProfileRepository;
    private final ModulRepository modulRepository;

    @Autowired
    public ModulController(ModulRepository modulRepository,
                           UserProfileRepository userProfileRepository) {
        this.modulRepository = modulRepository;
        this.userProfileRepository = userProfileRepository;
    }

    @PostMapping("/create")
    @PreAuthorize("hasAnyRole('ROLE_DOZENT', 'ROLE_ADMIN')")
    public String createModul(@ModelAttribute("modulForm") @Valid ModulForm modulForm,
                              BindingResult bindingResult,
                              @AuthenticationPrincipal String email) {
        UserProfile user = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("Benutzer mit der angegebenen E-Mail nicht gefunden.");
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });
        log.info("Modul-Erstellung gestartet durch Benutzer-ID: {}", user.getId());

        if (bindingResult.hasErrors()) {
            log.warn("Fehler beim Erstellen des Moduls: {}", bindingResult.getAllErrors());
            return "create-modul";
        }

        Modul modul = new Modul();
        modul.setTitel(modulForm.titel());
        modul.setBeschreibung(modulForm.beschreibung());
        modul.setCreatedAt(LocalDateTime.now());
        modul.setOwner(user);

        this.modulRepository.save(modul);
        log.info("Modul '{}' erfolgreich erstellt von Benutzer-ID: {}", modul.getTitel(), user.getId());

        return "redirect:/module/alle-module";
    }

    @PostMapping("/{modulId}/edit")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @modulRepository.existsByIdAndOwner_Email(#modulId, authentication.name)")
    public String updateModul(@PathVariable Long modulId,
                              @ModelAttribute("modulForm") @Valid ModulForm modulForm,
                              BindingResult bindingResult) {
        log.info("Modul-Bearbeitung gestartet für Modul-ID: {}", modulId);
        if (bindingResult.hasErrors()) {
            log.warn("Fehler beim Bearbeiten des Moduls {}: {}", modulId, bindingResult.getAllErrors());
            return "edit-modul";
        }

        Modul modul = modulRepository.findById(modulId)
                .orElseThrow(() -> {
                    log.error("Modul mit ID {} nicht gefunden für Bearbeitung.", modulId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });

        modul.setTitel(modulForm.titel());
        modul.setBeschreibung(modulForm.beschreibung());

        modulRepository.save(modul);
        log.info("Modul '{}' (ID: {}) erfolgreich bearbeitet.", modul.getTitel(), modulId);

        return "redirect:/module/alle-module";
    }

    @PostMapping("/{modulId}/delete")
    @Transactional
    @PreAuthorize("hasRole('ROLE_ADMIN') or @modulRepository.existsByIdAndOwner_Email(#modulId, authentication.name)")
    public String deleteModul(@PathVariable Long modulId) {
        log.info("Modul-Löschung gestartet für Modul-ID: {}", modulId);
        Modul modul = modulRepository.findById(modulId)
                .orElseThrow(() -> {
                    log.error("Modul mit ID {} nicht gefunden für Löschung.", modulId);
                    return new ResponseStatusException(HttpStatus.NOT_FOUND);
                });

        // Prüfe ob noch Kurse mit diesem Modul verknüpft sind
        if (!modul.getKurse().isEmpty()) {
            log.warn("Modul {} kann nicht gelöscht werden, da noch Kurse verknüpft sind.", modulId);
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Modul kann nicht gelöscht werden, da noch Kurse damit verknüpft sind");
        }

        modulRepository.deleteById(modulId);
        log.info("Modul '{}' (ID: {}) erfolgreich gelöscht.", modul.getTitel(), modulId);
        return "redirect:/module/alle-module";
    }
}