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
        if (bindingResult.hasErrors()) {
            return "create-kurs";
        }

        UserProfile currentUser = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        UserProfile kursLeiter;
        if (currentUser.getRole() == UserRole.ROLE_ADMIN) {
            kursLeiter = userProfileRepository.findById(kursForm.kursLeiterId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kursleiter not found"));
        } else {
            kursLeiter = currentUser;
        }

        Modul modul = modulRepository.findById(kursForm.modulId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Kurs kurs = new Kurs();
        kurs.setTitel(kursForm.titel());
        kurs.setBeschreibung(kursForm.beschreibung());
        kurs.setCreatedAt(LocalDateTime.now());
        kurs.setKursLeiter(kursLeiter);
        kurs.setModul(modul);

        this.kursRepository.save(kurs);

        return "redirect:/kurse/alle-kurse";
    }

    @PostMapping("/{kursId}/anmelden")
    @Transactional
    public String registerForKurs(@PathVariable Long kursId,
                                  @AuthenticationPrincipal String email) {
        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        UserProfile user = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        kurs.getTeilnehmende().add(user);
        user.getEnrolledKurse().add(kurs);
        kursRepository.save(kurs);

        return "redirect:/kurse/alle-kurse";
    }

    @PostMapping("/{kursId}/abmelden")
    @Transactional
    public String unregisterFromKurs(@PathVariable Long kursId,
                                     @AuthenticationPrincipal String email) {
        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        UserProfile user = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        kurs.getTeilnehmende().remove(user);
        user.getEnrolledKurse().remove(kurs);
        kursRepository.save(kurs);

        return "redirect:/kurse/alle-kurse";
    }

    @PostMapping("/{kursId}/remove/{userId}")
    @Transactional
    @PreAuthorize("hasRole('ROLE_ADMIN') or @kursRepository.findById(#kursId).get().getKursLeiter().getEmail() == authentication.name")
    public String removeParticipant(@PathVariable Long kursId, @PathVariable Long userId) {
        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        UserProfile user = userProfileRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        kurs.getTeilnehmende().remove(user);
        user.getEnrolledKurse().remove(kurs);
        kursRepository.save(kurs);

        return "redirect:/kurse/meine-kurse";
    }

    @PostMapping("/{kursId}/delete")
    @PreAuthorize("hasRole('ROLE_ADMIN') or @kursRepository.findById(#kursId).get().getKursLeiter().getEmail() == authentication.name")
    public String deleteKurs(@PathVariable Long kursId) {
        kursRepository.deleteById(kursId);
        return "redirect:/kurse/alle-kurse";
    }

    @PostMapping("/{kursId}/edit")
    @PreAuthorize("@kursRepository.findById(#kursId).get().getKursLeiter().getEmail() == authentication.name or hasRole('ROLE_ADMIN')")
    public String updateKurs(@PathVariable Long kursId, @ModelAttribute("kursForm") @Valid KursForm kursForm, BindingResult bindingResult, @AuthenticationPrincipal String email) {
        if (bindingResult.hasErrors()) {
            return "edit-kurs";
        }

        UserProfile currentUser = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        Modul modul = modulRepository.findById(kursForm.modulId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        kurs.setTitel(kursForm.titel());
        kurs.setBeschreibung(kursForm.beschreibung());
        kurs.setModul(modul);

        if (currentUser.getRole() == UserRole.ROLE_ADMIN) {
            UserProfile kursLeiter = userProfileRepository.findById(kursForm.kursLeiterId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kursleiter not found"));
            kurs.setKursLeiter(kursLeiter);
        }

        kursRepository.save(kurs);

        return "redirect:/kurse/alle-kurse";
    }
}
