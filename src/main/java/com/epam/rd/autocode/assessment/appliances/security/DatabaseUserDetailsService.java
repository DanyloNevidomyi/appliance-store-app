package com.epam.rd.autocode.assessment.appliances.security;

import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class DatabaseUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;
    private final ClientRepository clientRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("Loading user '{}' from the database", email);
        return employeeRepository.findByEmailIgnoreCase(email)
                .map(employee -> toUserDetails(employee.getEmail(), employee.getPassword(), Roles.EMPLOYEE))
                .or(() -> clientRepository.findByEmailIgnoreCase(email)
                        .map(client -> toUserDetails(client.getEmail(), client.getPassword(), Roles.CLIENT)))
                .orElseThrow(() -> new UsernameNotFoundException("No user with email " + email));
    }

    private UserDetails toUserDetails(String email, String passwordHash, String role) {
        return User.withUsername(email)
                .password(passwordHash)
                .roles(role)
                .build();
    }
}
