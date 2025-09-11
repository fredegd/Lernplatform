package com.lernplatform.controller.auth;

import org.springframework.stereotype.Controller;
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

    @GetMapping("/signup_error")
    public String showSignupError() {
        return "signup-error";
    }

    @GetMapping("/signin_error")
    public String showSigninError() {
        return "signin-error";
    }
}
