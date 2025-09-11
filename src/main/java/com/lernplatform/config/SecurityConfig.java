package com.lernplatform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;



@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/**").hasRole("ADMIN") // zugriff auf diese pfade ist nur für admins erlaubt
                        .requestMatchers("/einheiten/create/**").hasAnyRole("DOZENT", "ADMIN") // Einheit erstellen für Dozenten und Admins
                        .requestMatchers("/kurse/create").hasAnyRole("DOZENT", "ADMIN") // Kurs erstellen für Dozenten und Admins
                        .requestMatchers("/kurse/meine-kurse").authenticated() // Meine Kurse für alle authentifizierten Rollen
                        .requestMatchers("/module/create").hasAnyRole("DOZENT", "ADMIN")// Modul erstellen für Dozenten und Admins
                        .requestMatchers("/module/alle-module").authenticated() // Alle Module für alle authentifizierten Rollen
                        .requestMatchers("/nutzerprofil").authenticated() // Nutzerprofil für alle eingeloggten Benutzer
                        .requestMatchers(
                                "/register", "/login", "/signup_error", "/signin_error",
                                "/auth/register", "/auth/login", "/access-denied",
                                "*.css", "/kurse/alle-kurse",
                                "/h2-console/**", "/").permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true))
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/access-denied"))
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**", "/auth/register", "auth/login"))
                .logout(logout -> logout.logoutUrl("/logout") // standard logout controller. wird von spring bereitgestellt
                        .logoutSuccessUrl("/login")   // ziel url nach erfolgreichen logout
                        .invalidateHttpSession(true) // beende die session
                        .clearAuthentication(true) // lösche die authentifizierung
                        .deleteCookies("JSESSIONID") // lösche das cookie
                        .permitAll()); // erlaube allen users sich auszuloggen
        return http.build();
    }

}
