package com.lernplatform.controller.einheit;
import com.lernplatform.model.dto.EinheitForm;
import com.lernplatform.model.kurs.Kurs;
import com.lernplatform.model.einheit.Einheit;
import com.lernplatform.model.user.UserProfile;
import com.lernplatform.repository.KursRepository;
import com.lernplatform.repository.EinheitRepository;
import com.lernplatform.repository.UserProfileRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/einheiten")
public class EinheitController {

    private final UserProfileRepository userProfileRepository;
    private final KursRepository kursRepository;
    private final EinheitRepository einheitRepository;

    @Autowired
    public EinheitController(KursRepository kursRepository, UserProfileRepository userProfileRepository, EinheitRepository einheitRepository) {
        this.kursRepository = kursRepository;
        this.userProfileRepository = userProfileRepository;
        this.einheitRepository = einheitRepository;
    }

    @GetMapping("/create/{kursId}")
    public String showCreateEinheitForm(@PathVariable Long kursId,
                                      Model model,
                                      @AuthenticationPrincipal String email) {
        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        UserProfile user = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        // Nur der Kursleiter oder Admin darf das Erstellungsformular sehen
        if (!kurs.getKursLeiter().getId().equals(user.getId())
                && !user.getRole().equals(com.lernplatform.model.auth.UserRole.ROLE_ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        model.addAttribute("kurs", kurs);
        model.addAttribute("einheitForm", new EinheitForm("", ""));
        return "create-einheit";
    }

    @PostMapping("/create/{kursId}")
    public String createEinheit(@AuthenticationPrincipal String email,
                              @PathVariable Long kursId,
                              @Valid  @ModelAttribute("einheitForm") EinheitForm dto
                              //BindingResult bindingResult
                              ) {
        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        UserProfile user = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));


        // Nur der Kursleiter oder Admin darf Einheiten erstellen
        if (!kurs.getKursLeiter().getId().equals(user.getId())
                && !user.getRole().equals(com.lernplatform.model.auth.UserRole.ROLE_ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }


        Einheit einheit = new Einheit();
        einheit.setTitel(dto.titel());
        einheit.setEinheitInhalt(dto.einheitInhalt());
        einheit.setKurs(kurs);
        einheit.setCreatedAt(LocalDateTime.now());

        kurs.getEinheiten().add(einheit);
        this.kursRepository.save(kurs);

        return "redirect:/kurse/details/" + kursId;
    }

    @PostMapping("/delete/{einheitId}")
    public String deleteEinheit(@PathVariable Long einheitId, @AuthenticationPrincipal String email) {
        Einheit einheit = einheitRepository.findById(einheitId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Einheit not found"));

        Kurs kurs = einheit.getKurs();
        Long kursId = kurs.getId();

        UserProfile user = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        // Permission check: User must be the course leader or an admin
        if (!kurs.getKursLeiter().getId().equals(user.getId()) && !user.getRole().equals(com.lernplatform.model.auth.UserRole.ROLE_ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to delete this unit.");
        }

        einheitRepository.delete(einheit);

        return "redirect:/kurse/details/" + kursId;
    }
}

