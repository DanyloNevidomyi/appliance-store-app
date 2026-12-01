package com.epam.rd.autocode.assessment.appliances.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.security.authentication.event.LogoutSuccessEvent;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SecurityEventListener {

    @EventListener
    public void onLoginSuccess(AuthenticationSuccessEvent event) {
        log.info("SECURITY: user '{}' logged in with {}",
                event.getAuthentication().getName(), event.getAuthentication().getAuthorities());
    }

    @EventListener
    public void onLoginFailure(AbstractAuthenticationFailureEvent event) {
        log.warn("SECURITY: failed login for '{}': {}",
                event.getAuthentication().getName(), event.getException().getMessage());
    }

    @EventListener
    public void onLogout(LogoutSuccessEvent event) {
        log.info("SECURITY: user '{}' logged out", event.getAuthentication().getName());
    }
}
