package com.lernplatform.controller;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@ControllerAdvice
public class ErrorController {
//diese Methode fängt ResponseStatusException ab und leitet zu einer benutzerdefinierten Seite weiter
    // zum Beispiel bei einem 409 Conflict Fehler wenn ein Modul nicht gelöscht werden kann
    @ExceptionHandler(ResponseStatusException.class)
    public String handleResponseStatusException(ResponseStatusException ex, Model model) {
        if (ex.getStatusCode() == HttpStatus.CONFLICT) {
            model.addAttribute("message", ex.getReason() != null ? ex.getReason() :
                "Das Element kann nicht gelöscht werden, da es noch in Verwendung ist.");
            model.addAttribute("redirectUrl", "/module/alle-module");
            return "conflict-error";
        }
        throw ex;
    }

    //Diese Methode fängt AccessDeniedException ab und leitet zu einer benutzerdefinierten Seite weiter
    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(HttpServletRequest request, Model model) {
        String requestURI = request.getRequestURI();

        // Prüfe ob es sich um Create-Endpunkte handelt
        if (requestURI.contains("/create")) {
            model.addAttribute("message", "Sie haben keine Berechtigung, neue Inhalte zu erstellen. Nur Dozenten und Administratoren können Kurse und Module erstellen.");
            model.addAttribute("redirectUrl", "/");
            model.addAttribute("redirectText", "Zur Startseite");
            return "access-denied";
        }

        // Für andere Access Denied Fälle
        model.addAttribute("message", "Sie haben keine Berechtigung, auf diese Seite zuzugreifen.");
        model.addAttribute("redirectUrl", "/");
        model.addAttribute("redirectText", "Zur Startseite");
        return "access-denied";
    }

    @GetMapping("/access-denied")
    public String accessDenied(Model model) {
        model.addAttribute("message", "Zugriff verweigert");
        model.addAttribute("redirectUrl", "/");
        model.addAttribute("redirectText", "Zur Startseite");
        return "access-denied";
    }
}
