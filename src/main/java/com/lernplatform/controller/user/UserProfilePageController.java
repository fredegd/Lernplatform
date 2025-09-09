package com.lernplatform.controller.user;


import com.lernplatform.model.user.UserProfile;
import com.lernplatform.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Optional;


@Controller
public class UserProfilePageController {

    private final UserProfileService userProfileService;

    @Autowired
    public UserProfilePageController(UserProfileService userProfileService) {
        this.userProfileService = userProfileService;
    }

    @GetMapping("/nutzerprofil")
    public String profilePage(@AuthenticationPrincipal String email,
                              Model model){
        Optional<UserProfile> userProfile = userProfileService.findByEmail(email);
        if(userProfile.isPresent()){
            model.addAttribute("user", userProfile.get());
            return "user-profile";
        } else {
            return "user-not-found";
        }
    }

    @GetMapping("/all-users")
    public String allUsers(Model model) {
        List<UserProfile> userProfiles = userProfileService.findAll();
        model.addAttribute("users", userProfiles);
        return "all-users";
    }

}
