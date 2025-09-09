package com.lernplatform.controller;

import com.lernplatform.model.user.UserProfile;
import com.lernplatform.repository.UserProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomePageController {

    private final UserProfileRepository userProfileRepository;

    @Autowired
    public HomePageController(UserProfileRepository userProfileRepository) {
        this.userProfileRepository = userProfileRepository;
    }

    @GetMapping("/")
    public String home(Model model, @AuthenticationPrincipal String email) {
        if (email != null) {
            userProfileRepository.findByEmail(email).ifPresent(user -> {
                model.addAttribute("currentUser", user);
            });
        }
        return "index";
    }
}
