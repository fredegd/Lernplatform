package com.lernplatform.controller.modul;

import com.lernplatform.model.dto.ModulForm;
import com.lernplatform.model.modul.Modul;
import com.lernplatform.repository.ModulRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/module")
public class ModulPageController {

    private final ModulRepository modulRepository;

    @Autowired
    public ModulPageController(ModulRepository modulRepository) {
        this.modulRepository = modulRepository;
    }

    @GetMapping("/alle-module")
    public String showAllModule(Model model,
                                @AuthenticationPrincipal String loggedUserName,
                                Authentication authentication) {
        List<Modul> module = modulRepository.findAll();

        // Erstelle eine Set von Modul-IDs, die dem aktuellen Benutzer gehören
        Set<Long> userOwnedModuleIds = module.stream()
                .filter(modul -> modul.getOwner().getEmail().equals(loggedUserName))
                .map(Modul::getId)
                .collect(Collectors.toSet());

        // Prüfe ob der Benutzer Admin ist
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

        model.addAttribute("loggedUserName", loggedUserName);
        model.addAttribute("module", module);
        model.addAttribute("userOwnedModuleIds", userOwnedModuleIds);
        return "alle-module";
    }

    @GetMapping("/{modulId}")
    public String showModulDetails(@PathVariable Long modulId, Model model) {
        Optional<Modul> modulOptional = modulRepository.findById(modulId);
        if (modulOptional.isEmpty()) {
            return "modul-not-found";
        }
        model.addAttribute("modul", modulOptional.get());
        return "modul-details";
    }

    @GetMapping("/create")
    @PreAuthorize("hasAnyRole('ROLE_DOZENT', 'ROLE_ADMIN')")
    public String showCreateModulForm(Model model) {
        model.addAttribute("modulForm", new ModulForm("", ""));
        return "create-modul";
    }

    @GetMapping("/{modulId}/edit")
    @PreAuthorize("hasAnyRole('ROLE_DOZENT', 'ROLE_ADMIN')")
    public String showEditModulForm(@PathVariable Long modulId, Model model) {
        Optional<Modul> modulOptional = modulRepository.findById(modulId);
        if (modulOptional.isEmpty()) {
            return "modul-not-found";
        }
        Modul modul = modulOptional.get();
        ModulForm modulForm = new ModulForm(modul.getTitel(), modul.getBeschreibung());
        model.addAttribute("modulForm", modulForm);
        model.addAttribute("modulId", modulId);
        return "edit-modul";
    }
}
