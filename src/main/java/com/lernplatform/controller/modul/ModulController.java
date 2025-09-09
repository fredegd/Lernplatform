package com.lernplatform.controller.modul;

import com.lernplatform.model.modul.Modul;
import com.lernplatform.repository.ModulRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/module")
public class ModulController {

    private final ModulRepository modulRepository;

    @Autowired
    public ModulController(ModulRepository modulRepository) {
        this.modulRepository = modulRepository;
    }

    @PostMapping("/create")
    @PreAuthorize("hasRole('ROLE_DOZENT')")
    public String createModul(@ModelAttribute("modul") @Valid Modul modul, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "create-modul";
        }
        modulRepository.save(modul);
        return "redirect:/module/alle-module";
    }

    @PostMapping("/{modulId}/edit")
    @PreAuthorize("hasRole('ROLE_DOZENT')")
    public String updateModul(@PathVariable Long modulId, @ModelAttribute("modul") @Valid Modul modulDetails, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "edit-modul";
        }
        Modul modul = modulRepository.findById(modulId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid modul Id:" + modulId));
        modul.setTitel(modulDetails.getTitel());
        modul.setBeschreibung(modulDetails.getBeschreibung());
        modulRepository.save(modul);
        return "redirect:/module/alle-module";
    }

    @PostMapping("/{modulId}/delete")
    @PreAuthorize("hasRole('ROLE_DOZENT')")
    public String deleteModul(@PathVariable Long modulId) {
        modulRepository.deleteById(modulId);
        return "redirect:/module/alle-module";
    }
}
