package com.lernplatform.controller.auth;

import com.lernplatform.model.dto.LogInRequest;
import com.lernplatform.model.dto.SignUpRequest;
import com.lernplatform.service.auth.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {this.authService = authService;}

    @PostMapping("/register")
    public String signup(@ModelAttribute SignUpRequest dto) {
        // Check if password and confirmPassword match
        if (!dto.password().equals(dto.confirmPassword())) {
            return "redirect:/signup_error?reason=password_mismatch";
        }

        // Validate password strength
        if (dto.password().length() < 6) {
            return "redirect:/signup_error?reason=password_too_short";
        }

        // Validate email format
        if (!dto.email().contains("@")) {
            return "redirect:/signup_error?reason=invalid_email";
        }

        try {
            this.authService.register(dto);
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("already exists")) {
                return "redirect:/signup_error?reason=email_exists";
            }
            return "redirect:/signup_error?reason=unknown_error";
        }
    }

    @PostMapping("/login")
    public String login(@ModelAttribute LogInRequest dto, HttpServletRequest request) {
        // Basic validation
        if (dto.email() == null || dto.email().isEmpty() ||
            dto.password() == null || dto.password().isEmpty()) {
            return "redirect:/signin_error?reason=empty_fields";
        }

        try {
            this.authService.login(dto, request);
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            if (e.getMessage().contains("Email not found")) {
                return "redirect:/signin_error?reason=email_not_found";
            } else if (e.getMessage().contains("Password does not match")) {
                return "redirect:/signin_error?reason=wrong_password";
            }
            return "redirect:/signin_error?reason=unknown_error";
        }
    }

}
