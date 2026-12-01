package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.security.DatabaseUserDetailsService;
import com.epam.rd.autocode.assessment.appliances.security.Roles;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DefaultAuthenticationEventPublisher;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.web.util.matcher.AntPathRequestMatcher.antMatcher;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private static final String[] STAFF = {Roles.ADMIN, Roles.EMPLOYEE};

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationManager authenticationManager)
            throws Exception {
        http
                .authenticationManager(authenticationManager)
                .authorizeHttpRequests(auth -> auth
                        // antMatcher everywhere with h2-console there are 2 servlets and plain "/path" strings crash on startup
                        .requestMatchers(antMatcher("/"), antMatcher("/login"), antMatcher("/error"),
                                antMatcher("/css/**"), antMatcher("/h2-console/**")).permitAll()
                        .requestMatchers(antMatcher("/clients/**"), antMatcher("/employees/**")).hasAnyRole(STAFF)
                        .requestMatchers(antMatcher("/manufacturers/add"), antMatcher("/manufacturers/add-manufacturer"),
                                antMatcher("/manufacturers/*/edit"), antMatcher("/manufacturers/*/delete")).hasAnyRole(STAFF)
                        .requestMatchers(antMatcher("/appliances/add"), antMatcher("/appliances/add-appliance"),
                                antMatcher("/appliances/*/edit"), antMatcher("/appliances/*/delete")).hasAnyRole(STAFF)
                        .requestMatchers(antMatcher("/orders/*/approved"), antMatcher("/orders/*/unapproved")).hasAnyRole(STAFF)
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll())

                // h2 console can't send the csrf token, so only it is excluded
                .csrf(csrf -> csrf.ignoringRequestMatchers(antMatcher("/h2-console/**")))

                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }

    @Bean
        public AuthenticationManager authenticationManager(DatabaseUserDetailsService databaseUserDetailsService,
                                                       PasswordEncoder passwordEncoder,
                                                       ApplicationEventPublisher eventPublisher) {
        DaoAuthenticationProvider inMemoryProvider = new DaoAuthenticationProvider();
        inMemoryProvider.setUserDetailsService(inMemoryUsers(passwordEncoder));
        inMemoryProvider.setPasswordEncoder(passwordEncoder);

        DaoAuthenticationProvider databaseProvider = new DaoAuthenticationProvider();
        databaseProvider.setUserDetailsService(databaseUserDetailsService);
        databaseProvider.setPasswordEncoder(passwordEncoder);

        // in-memory admin is checked first, then db users (employees/clients)
        ProviderManager manager = new ProviderManager(inMemoryProvider, databaseProvider);
        // don't remove - without it SecurityEventListener never gets login events
        manager.setAuthenticationEventPublisher(new DefaultAuthenticationEventPublisher(eventPublisher));
        return manager;
    }

    private UserDetailsService inMemoryUsers(PasswordEncoder passwordEncoder) {
        return new InMemoryUserDetailsManager(
                User.withUsername("admin")
                        .password(passwordEncoder.encode("Admin123!"))
                        .roles(Roles.ADMIN)
                        .build());
    }
}
