package com.epam.rd.autocode.assessment.appliances.web;

import org.junit.jupiter.api.Test;
import org.springframework.security.test.context.support.WithMockUser;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.logout;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SecurityIntegrationTest extends AbstractWebIntegrationTest {

    @Test
    void homeAndLoginPagesArePublic() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/login")).andExpect(status().isOk())
                .andExpect(content().string(containsString("name=\"_csrf\"")));
    }

    @Test
    void anonymousUserIsSentToTheLoginPage() throws Exception {
        mvc.perform(get("/orders"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void adminLogsInWithTheInMemoryAccount() throws Exception {
        mvc.perform(formLogin("/login").user("admin").password("Admin123!"))
                .andExpect(authenticated().withUsername("admin").withRoles("ADMIN"));
    }

    @Test
    void employeeLogsInWithADatabaseAccount() throws Exception {
        mvc.perform(formLogin("/login").user("phobos@gmail.com").password("Employee123!"))
                .andExpect(authenticated().withUsername("phobos@gmail.com").withRoles("EMPLOYEE"));
    }

    @Test
    void clientLogsInWithADatabaseAccount() throws Exception {
        mvc.perform(formLogin("/login").user("mercury@gmail.com").password("Client123!"))
                .andExpect(authenticated().withUsername("mercury@gmail.com").withRoles("CLIENT"));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(formLogin("/login").user("phobos@gmail.com").password("wrong"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void logoutRedirectsToLoginPage() throws Exception {
        mvc.perform(logout("/logout")).andExpect(redirectedUrl("/login?logout"));
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientCannotOpenStaffPages() throws Exception {
        mvc.perform(get("/clients")).andExpect(status().isForbidden());
        mvc.perform(get("/employees")).andExpect(status().isForbidden());
        mvc.perform(get("/appliances/add")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientCannotApproveOrders() throws Exception {
        mvc.perform(post("/orders/1/approved").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void employeeSeesClientsButNeverPasswordHashes() throws Exception {
        mvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("mercury@gmail.com")))
                .andExpect(content().string(not(containsString("$2a$"))));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void postWithoutCsrfTokenIsRejected() throws Exception {
        mvc.perform(post("/manufacturers/add-manufacturer").param("name", "Bosch"))
                .andExpect(status().isForbidden());
    }
}
