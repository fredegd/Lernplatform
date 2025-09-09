package com.lernplatform.controller.auth;

import com.lernplatform.model.dto.SignUpRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AuthPageController {

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegister() {return "register";}

    @GetMapping("/logout")
    public String showLogout() {return "logout";}
}
