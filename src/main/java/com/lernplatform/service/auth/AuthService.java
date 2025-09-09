package com.lernplatform.service.auth;


import com.lernplatform.model.user.UserProfile;
import com.lernplatform.model.auth.UserRole;
import com.lernplatform.model.dto.LogInRequest;
import com.lernplatform.model.dto.SignUpRequest;
import com.lernplatform.repository.UserProfileRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthService {

    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(UserProfileRepository userProfileRepository,
                       PasswordEncoder passwordEncoder) {
        this.userProfileRepository = userProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserProfile register(SignUpRequest dto) {
        if (this.userProfileRepository.findByEmail(dto.email()).isPresent()) {
            throw new IllegalArgumentException("User name already exists");
        }
        UserProfile userProfile = new UserProfile();
        userProfile.setPassword(passwordEncoder.encode(dto.password()));
        userProfile.setEmail(dto.email());
        userProfile.setVorname(dto.vorname());
        userProfile.setNachname(dto.nachname());
        userProfile.setMatrikelNummer(dto.matrikelNummer());
        //diese block if-else setzt die Rolle des Users basierend auf der Email-Domain
        //z.B. alle mit @iu-pro.org bekommen die Rolle DOZENT
        //alle mit @iu-stu.org bekommen die Rolle STUDENT
        //nutzer mit genau "admin@iu.org" wird ADMIN zugewiesen
        if (userProfile.getEmail().contains("@iu-pro.org")){
            userProfile.setRole(UserRole.ROLE_DOZENT);
        } else if (userProfile.getEmail().contains("@iu-stu.org")){
            userProfile.setRole(UserRole.ROLE_STUDENT);
            userProfile.setStudiengang(dto.studiengang());
        }else if (userProfile.getEmail().matches ("admin@iu.org")){
            userProfile.setRole(UserRole.ROLE_ADMIN);
        }
        return this.userProfileRepository.save(userProfile);
    }

    public UserProfile authenticate(String email, String password) {
        UserProfile userProfile = this.userProfileRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Email not found"));

        if (!this.passwordEncoder.matches(password, userProfile.getPassword())) {
            throw new IllegalArgumentException("Password does not match");
        }

        return userProfile;
    }

    public UserProfile login(LogInRequest dto, HttpServletRequest request) {

        UserProfile user = this.authenticate(dto.email(), dto.password());

        // nach erfolgreicher authentifizierung, wird ein authentication token erstellt
        // dieser token wird in den security context geschrieben
        // der security context wird in die session geschrieben
        // damit ist der user eingeloggt und kann auf geschützte ressourcen zugreifen
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                user.getEmail(),
                null,
                List.of(new SimpleGrantedAuthority(user.getRole().name())) // liest die rollen Enum aus und konvertiert zu einem String
        );

        SecurityContext context = SecurityContextHolder.createEmptyContext(); // hole neuen, leeren context
        context.setAuthentication(authToken); //  schreibt token in den context
        SecurityContextHolder.setContext(context); // setzt den context als aktuellen security context

        // zum schluss: request abarbeiten und session eröffnen
        HttpSession session = request.getSession(true);
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                context
        );

        return user;
    }



}
