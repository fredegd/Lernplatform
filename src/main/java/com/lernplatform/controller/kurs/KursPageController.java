package com.lernplatform.controller.kurs;

import com.lernplatform.model.auth.UserRole;
import com.lernplatform.model.dto.KursForm;
import com.lernplatform.model.kurs.Kurs;
import com.lernplatform.model.einheit.Einheit;
import com.lernplatform.model.modul.Modul;
import com.lernplatform.model.user.UserProfile;
import com.lernplatform.repository.KursRepository;
import com.lernplatform.repository.ModulRepository;
import com.lernplatform.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/kurse")
public class KursPageController {
    private final UserProfileRepository userProfileRepository;
    private final KursRepository kursRepository;
    private final ModulRepository modulRepository;

    @Autowired
    public KursPageController(UserProfileRepository userProfileRepository,
                              KursRepository kursRepository,
                              ModulRepository modulRepository) {
        this.userProfileRepository = userProfileRepository;
        this.kursRepository = kursRepository;
        this.modulRepository = modulRepository;
    }

    @GetMapping("/create")
    @PreAuthorize("hasRole('ROLE_DOZENT')")
    public String showCreateKursForm(Model model) {
        model.addAttribute("kursForm", new KursForm("", "", null));
        model.addAttribute("module", modulRepository.findAll());
        return "create-kurs";
    }

    @GetMapping("/meine-kurse")
    @PreAuthorize("hasAnyRole('ROLE_STUDENT', 'ROLE_DOZENT', 'ROLE_ADMIN')")
    public String showMeineKurse(Model model, @AuthenticationPrincipal String email) {
        UserProfile user = userProfileRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        List<Kurs> kurse;
        if (user.getRole() == UserRole.ROLE_DOZENT || user.getRole() == UserRole.ROLE_ADMIN) {
            kurse = kursRepository.findByKursLeiter_IdOrderByCreatedAtDesc(user.getId());
        } else {
            kurse = new ArrayList<>(user.getEnrolledKurse());
        }

        model.addAttribute("kurse", kurse);
        model.addAttribute("user", user);

        return "meine-kurse";
    }

    @GetMapping("/by-teacher/{kursLeiterId}")
    public String kursLeiterKurse(@PathVariable Long kursLeiterId,
                                  Model model,
                                  @AuthenticationPrincipal String loggedUserName) {
        UserProfile userProfile = this.userProfileRepository.findById(kursLeiterId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<Kurs> kurse = kursRepository.findByKursLeiter_IdOrderByCreatedAtDesc(kursLeiterId);
        kurse = fetchEinheitenByKursId(kurse);
        model.addAttribute("user", userProfile);
        model.addAttribute("kurse", kurse);
        model.addAttribute("loggedUserName", loggedUserName);
        return "all-kurse";
    }

    @GetMapping("/alle-kurse")
    public String showAllKurse(Model model,
                               @AuthenticationPrincipal String email) {
        List<Kurs> kursList = this.kursRepository.findAllWithTeilnehmende();
        kursList = this.fetchEinheitenByKursId(kursList);
        if (email != null) {
            UserProfile userProfile = this.userProfileRepository.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            UserRole loggedUserRole = userProfile.getRole();
            model.addAttribute("kurse", kursList);
            model.addAttribute("user", userProfile);
            model.addAttribute("loggedUserRole", loggedUserRole.name());
        }
        model.addAttribute("alle-kurse", kursList);
        return "alle-kurse";
    }


    @GetMapping("/{kursId}/edit")
    public String showEditKursForm(@PathVariable Long kursId,
                                   Model model) {

        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));

        model.addAttribute("kurs", kurs);
        model.addAttribute("kursForm", new KursForm(kurs.getTitel(), kurs.getBeschreibung(), kurs.getModul().getId()));
        model.addAttribute("module", modulRepository.findAll());

        return "edit-kurs";
    }

    @GetMapping("/details/{kursId}")
    public String showKursDetails(@PathVariable Long kursId, Model model, @AuthenticationPrincipal String email) {
        Kurs kurs = kursRepository.findById(kursId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<Einheit> einheiten = kursRepository.findEinheitenByKursId(kursId);
        kurs.setEinheiten(einheiten);

        // Aktuellen Benutzer für Template-Berechtigung hinzufügen
        if (email != null) {
            UserProfile currentUser = userProfileRepository.findByEmail(email)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            model.addAttribute("currentUser", currentUser);
        }

        model.addAttribute("kurs", kurs);
        return "kurs-details";
    }

    private List<Kurs> fetchEinheitenByKursId(List<Kurs> kurse) {
        List<Kurs> result = new ArrayList<>();
        for (Kurs kurs : kurse) {
            List<Einheit> einheiten = kursRepository.findEinheitenByKursId(kurs.getId());
            kurs.setEinheiten(einheiten);
            result.add(kurs);
        }
        return result;
    }
}
