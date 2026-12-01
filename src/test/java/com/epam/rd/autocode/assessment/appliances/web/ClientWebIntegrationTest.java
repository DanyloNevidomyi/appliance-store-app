package com.epam.rd.autocode.assessment.appliances.web;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WithMockUser(username = "mercury@gmail.com", roles = "CLIENT")
class ClientWebIntegrationTest extends AbstractWebIntegrationTest {

    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private OrdersRepository ordersRepository;
    @Autowired
    private ApplianceRepository applianceRepository;

    private Client mercury;
    private Client venus;
    private Employee phobos;
    private Orders mercuryOrder;
    private Orders venusOrder;

    @BeforeEach
    void createOrders() {
        mercury = clientRepository.findByEmailIgnoreCase("mercury@gmail.com").orElseThrow();
        venus = clientRepository.findByEmailIgnoreCase("venus@gmail.com").orElseThrow();
        phobos = employeeRepository.findByEmailIgnoreCase("phobos@gmail.com").orElseThrow();
        mercuryOrder = ordersRepository.save(new Orders(null, phobos, mercury, new HashSet<>(), false));
        venusOrder = ordersRepository.save(new Orders(null, phobos, venus, new HashSet<>(), false));
    }

    @Test
    void clientSeesOnlyHisOwnOrders() throws Exception {
        mvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("mercury@gmail.com")))
                .andExpect(content().string(not(containsString("venus@gmail.com"))));
    }

    @Test
    void clientCanOpenHisOwnOrder() throws Exception {
        mvc.perform(get("/orders/" + mercuryOrder.getId() + "/edit")).andExpect(status().isOk());
    }

    @Test
    void clientCannotOpenSomeoneElsesOrder() throws Exception {
        mvc.perform(get("/orders/" + venusOrder.getId() + "/edit")).andExpect(status().isForbidden());
        mvc.perform(post("/orders/" + venusOrder.getId() + "/delete").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    void newOrderFormOffersOnlyTheClientHimself() throws Exception {
        mvc.perform(get("/orders/add"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("mercury@gmail.com")))
                .andExpect(content().string(not(containsString("venus@gmail.com"))));
    }

    @Test
    void clientCanCreateAnOrderForHimself() throws Exception {
        mvc.perform(post("/orders/add-order").with(csrf())
                        .param("clientId", mercury.getId().toString()).param("employeeId", phobos.getId().toString()))
                .andExpect(redirectedUrlPattern("/orders/*/edit"));
    }

    @Test
    void clientCannotCreateAnOrderForAnotherClient() throws Exception {
        mvc.perform(post("/orders/add-order").with(csrf())
                        .param("clientId", venus.getId().toString()).param("employeeId", phobos.getId().toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    void clientAlwaysPaysTheCataloguePrice() throws Exception {
        Appliance claw = applianceRepository.findAll().stream()
                .filter(a -> a.getName().equals("Claw")).findFirst().orElseThrow();

        mvc.perform(post("/orders/" + mercuryOrder.getId() + "/add-into-order").with(csrf())
                        .param("applianceId", claw.getId().toString())
                        .param("numbers", "1")
                        .param("price", "0.01"))
                .andExpect(redirectedUrl("/orders/" + mercuryOrder.getId() + "/edit"));

        Orders reloaded = ordersRepository.findById(mercuryOrder.getId()).orElseThrow();
        assertThat(reloaded.getOrderRowSet().iterator().next().getAmount()).isEqualByComparingTo(claw.getPrice());
    }

    @Test
    void clientMayBrowseTheCatalogueButNotEditIt() throws Exception {
        mvc.perform(get("/appliances")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString("/appliances/add"))));
        mvc.perform(get("/manufacturers")).andExpect(status().isOk());
        mvc.perform(post("/manufacturers/add-manufacturer").with(csrf()).param("name", "X"))
                .andExpect(status().isForbidden());
    }
}
