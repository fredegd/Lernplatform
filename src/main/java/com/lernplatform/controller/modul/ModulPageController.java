package com.lernplatform.controller.modul;

import com.lernplatform.model.modul.Modul;
import com.lernplatform.repository.ModulRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Controller
@RequestMapping("/module")
public class ModulPageController {

    private final ModulRepository modulRepository;

    @Autowired
    public ModulPageController(ModulRepository modulRepository) {
        this.modulRepository = modulRepository;
    }

    @GetMapping("/alle-module")
    public String showAllModule(Model model) {
        List<Modul> module = modulRepository.findAll();
        model.addAttribute("module", module);
        return "alle-module";
    }

    @GetMapping("/{modulId}")
    public String showModulDetails(@PathVariable Long modulId, Model model) {
        Modul modul = modulRepository.findById(modulId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("modul", modul);
        return "modul-details";
    }

    @GetMapping("/create")
    @PreAuthorize("hasRole('ROLE_DOZENT')")
    public String showCreateModulForm(Model model) {
        model.addAttribute("modul", new Modul());
        return "create-modul";
    }

    @GetMapping("/{modulId}/edit")
    @PreAuthorize("hasRole('ROLE_DOZENT')")
    public String showEditModulForm(@PathVariable Long modulId, Model model) {
        Modul modul = modulRepository.findById(modulId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("modul", modul);
        return "edit-modul";
    }
}
