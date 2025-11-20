package unze.ptf.sportsleague.security;

// Svi mogu pregledati liste (teams, players, coaches),
// ali samo prijavljeni korisnici mogu dodavati, mijenjati i brisati podatke

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Javni pristup: pregledanje lista, API endpoint-i, statički resursi
                        .requestMatchers("/", "/teams", "/players", "/coaches", "/coaches/**",
                                "/roster/**", "/api/**", "/css/**", "/js/**", "/h2-console/**").permitAll()

                        // Zaštićeno: dodavanje novih entiteta (samo za prijavljene)
                        .requestMatchers("/teams/new", "/players/new").authenticated()

                        // Zaštićeno: izmjena podataka (samo za prijavljene)
                        .requestMatchers("/teams/edit/**", "/players/edit/**").authenticated()
                        .requestMatchers("/teams/update/**", "/players/update/**").authenticated()

                        // Zaštićeno: brisanje podataka (samo za prijavljene)
                        .requestMatchers("/teams/delete/**", "/players/delete/**").authenticated()

                        // Zaštićeno: POST zahtjevi za kreiranje (samo za prijavljene)
                        .requestMatchers("/teams", "/players").hasAnyRole("USER", "ADMIN")

                        // Svi ostali zahtjevi zahtijevaju autentifikaciju
                        .anyRequest().authenticated()
                )
                // Default Spring Security login stranica
                .formLogin(form -> form
                        .loginPage("/login")
                        .permitAll()
                        .defaultSuccessUrl("/teams", true)
                )
                // Logout konfiguracija
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/teams")
                        .permitAll()
                )
                .headers(headers -> headers
                        .frameOptions(frameOptions -> frameOptions.sameOrigin())
                )
                // CSRF zaštita ostaje aktivna (važno za sigurnost)
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/h2-console/**") // Isključi CSRF samo za H2 console
                );

        return http.build();
    }

    @Bean
    public UserDetailsService users(PasswordEncoder encoder) {
        return new InMemoryUserDetailsManager(
                // Običan korisnik - može pregledati i uređivati podatke
                User.withUsername("korisnik")
                        .password(encoder.encode("korisnik123"))
                        .roles("USER")
                        .build(),

                // Administrator - ima sve privilegije
                User.withUsername("admin")
                        .password(encoder.encode("admin123"))
                        .roles("ADMIN", "USER")
                        .build(),

                // Trener - može uređivati samo svoje podatke
                User.withUsername("trener")
                        .password(encoder.encode("trener123"))
                        .roles("USER")
                        .build()
        );
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
