package com.epam.rd.autocode.assessment.appliances.web;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrlPattern;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WithMockUser(username = "phobos@gmail.com", roles = "EMPLOYEE")
class StaffWebIntegrationTest extends AbstractWebIntegrationTest {

    @Autowired
    private ManufacturerRepository manufacturerRepository;
    @Autowired
    private ApplianceRepository applianceRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private OrdersRepository ordersRepository;

    @Test
    void allListPagesRender() throws Exception {
        for (String url : List.of("/", "/manufacturers", "/appliances", "/clients", "/employees", "/orders")) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
        for (String url : List.of("/manufacturers/add", "/appliances/add", "/clients/add", "/employees/add", "/orders/add")) {
            mvc.perform(get(url)).andExpect(status().isOk());
        }
    }

    @Test
    void validManufacturerIsSaved() throws Exception {
        mvc.perform(post("/manufacturers/add-manufacturer").with(csrf()).param("name", "Bosch"))
                .andExpect(redirectedUrl("/manufacturers"))
                .andExpect(flash().attribute("success", "message.saved"));
        assertThat(manufacturerRepository.findAll()).extracting(Manufacturer::getName).contains("Bosch");
    }

    @Test
    void blankNameIsShownAsFieldError() throws Exception {
        mvc.perform(post("/manufacturers/add-manufacturer").with(csrf()).param("name", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("manufacture/newManufacturer"))
                .andExpect(model().attributeHasFieldErrors("manufacturer", "name"))
                .andExpect(content().string(containsString("is-invalid")))
                .andExpect(content().string(containsString("Name is required.")));
    }

    @Test
    void validationMessagesFollowTheChosenLanguage() throws Exception {
        mvc.perform(post("/manufacturers/add-manufacturer").with(csrf()).param("name", "").param("lang", "uk"))
                .andExpect(model().attributeHasFieldErrors("manufacturer", "name"))
                .andExpect(content().string(containsString("обовʼязкові")));
    }

    @Test
    void weakPasswordIsRejected() throws Exception {
        mvc.perform(post("/clients/add-client").with(csrf())
                        .param("name", "Pluto").param("email", "pluto@gmail.com")
                        .param("password", "weak").param("card", "1234-5678"))
                .andExpect(view().name("client/newClient"))
                .andExpect(model().attributeHasFieldErrors("client", "password"));
    }

    @Test
    void passwordIsRequiredForANewClient() throws Exception {
        mvc.perform(post("/clients/add-client").with(csrf())
                        .param("name", "Pluto").param("email", "pluto@gmail.com")
                        .param("password", "").param("card", "1234-5678"))
                .andExpect(model().attributeHasFieldErrors("client", "password"));
    }

    @Test
    void emailOfAnotherAccountIsRejected() throws Exception {
        mvc.perform(post("/clients/add-client").with(csrf())
                        .param("name", "Pluto").param("email", "phobos@gmail.com")
                        .param("password", "Strong123!").param("card", "1234-5678"))
                .andExpect(model().attributeHasFieldErrors("client", "email"));
    }

    @Test
    void badCardFormatIsRejected() throws Exception {
        mvc.perform(post("/clients/add-client").with(csrf())
                        .param("name", "Pluto").param("email", "pluto@gmail.com")
                        .param("password", "Strong123!").param("card", "12345678"))
                .andExpect(model().attributeHasFieldErrors("client", "card"));
    }

    @Test
    void newClientIsStoredWithBcryptHash() throws Exception {
        mvc.perform(post("/clients/add-client").with(csrf())
                        .param("name", "Pluto").param("email", "pluto@gmail.com")
                        .param("password", "Strong123!").param("card", "1234-5678"))
                .andExpect(redirectedUrl("/clients"));

        Client saved = clientRepository.findByEmailIgnoreCase("pluto@gmail.com").orElseThrow();
        assertThat(saved.getPassword()).startsWith("$2a$").isNotEqualTo("Strong123!");
    }

    @Test
    void editingClientWithEmptyPasswordKeepsTheOldOne() throws Exception {
        Client mercury = clientRepository.findByEmailIgnoreCase("mercury@gmail.com").orElseThrow();
        String oldHash = mercury.getPassword();

        mvc.perform(get("/clients/" + mercury.getId() + "/edit")).andExpect(status().isOk())
                .andExpect(content().string(not(containsString(oldHash))));

        mvc.perform(post("/clients/" + mercury.getId() + "/edit").with(csrf())
                        .param("id", mercury.getId().toString())
                        .param("name", "Mercury Renamed").param("email", "mercury@gmail.com")
                        .param("password", "").param("card", "5326-1111"))
                .andExpect(redirectedUrl("/clients"));

        Client updated = clientRepository.findById(mercury.getId()).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Mercury Renamed");
        assertThat(updated.getPassword()).isEqualTo(oldHash);
    }

    @Test
    void employeeCanBeCreatedEditedAndDeleted() throws Exception {
        mvc.perform(post("/employees/add-employee").with(csrf())
                        .param("name", "Titan").param("email", "titan@gmail.com")
                        .param("password", "Strong123!").param("department", "sales"))
                .andExpect(redirectedUrl("/employees"));
        Long id = employeeRepository.findByEmailIgnoreCase("titan@gmail.com").orElseThrow().getId();

        mvc.perform(get("/employees/" + id + "/edit")).andExpect(status().isOk());
        mvc.perform(post("/employees/" + id + "/edit").with(csrf())
                        .param("id", id.toString()).param("name", "Titan").param("email", "titan@gmail.com")
                        .param("password", "").param("department", "security"))
                .andExpect(redirectedUrl("/employees"));
        assertThat(employeeRepository.findById(id).orElseThrow().getDepartment()).isEqualTo("security");

        mvc.perform(post("/employees/" + id + "/delete").with(csrf())).andExpect(redirectedUrl("/employees"));
        assertThat(employeeRepository.findById(id)).isEmpty();
    }

    @Test
    void textInANumberFieldShowsAConversionError() throws Exception {
        Long samsungId = manufacturerByName("Samsung").getId();
        mvc.perform(post("/appliances/add-appliance").with(csrf())
                        .param("name", "Test").param("category", "BIG").param("model", "T-1")
                        .param("manufacturerId", samsungId.toString()).param("powerType", "AC220")
                        .param("characteristic", "c").param("description", "d")
                        .param("power", "abc").param("price", "10.00"))
                .andExpect(view().name("appliance/newAppliance"))
                .andExpect(model().attributeHasFieldErrors("appliance", "power"))
                .andExpect(content().string(containsString("Please enter a whole number.")));
    }

    @Test
    void applianceCanBeCreatedAndEdited() throws Exception {
        Long samsungId = manufacturerByName("Samsung").getId();
        mvc.perform(post("/appliances/add-appliance").with(csrf())
                        .param("name", "Fridgy").param("category", "BIG").param("model", "FR-1")
                        .param("manufacturerId", samsungId.toString()).param("powerType", "AC220")
                        .param("characteristic", "300 L").param("description", "Fridge")
                        .param("power", "150").param("price", "499.90"))
                .andExpect(redirectedUrl("/appliances"));
        Appliance fridgy = applianceByName("Fridgy");
        assertThat(fridgy.getManufacturer().getName()).isEqualTo("Samsung");

        mvc.perform(get("/appliances/" + fridgy.getId() + "/edit")).andExpect(status().isOk());
        mvc.perform(post("/appliances/" + fridgy.getId() + "/edit").with(csrf())
                        .param("id", fridgy.getId().toString())
                        .param("name", "Fridgy").param("category", "BIG").param("model", "FR-2")
                        .param("manufacturerId", samsungId.toString()).param("powerType", "AC220")
                        .param("characteristic", "300 L").param("description", "Fridge")
                        .param("power", "150").param("price", "459.90"))
                .andExpect(redirectedUrl("/appliances"));
        assertThat(applianceByName("Fridgy").getModel()).isEqualTo("FR-2");
    }

    @Test
    void deletingAManufacturerInUseShowsConflictPage() throws Exception {
        Long samsungId = manufacturerByName("Samsung").getId();
        mvc.perform(post("/manufacturers/" + samsungId + "/delete").with(csrf()))
                .andExpect(status().isConflict())
                .andExpect(view().name("error"))
                .andExpect(content().string(containsString("Samsung")));
    }

    @Test
    void unknownOrderShowsNotFoundPage() throws Exception {
        mvc.perform(get("/orders/999999/edit"))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"))
                .andExpect(content().string(containsString("999999")));
    }

    @Test
    void invalidIdInUrlShowsBadRequestPage() throws Exception {
        mvc.perform(get("/orders/abc/edit"))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"));
    }

    @Test
    void searchFiltersAppliances() throws Exception {
        mvc.perform(get("/appliances").param("keyword", "claw"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("appliances", hasSize(1)))
                .andExpect(content().string(containsString("Claw")))
                .andExpect(content().string(not(containsString("Bane"))));
    }

    @Test
    void appliancesArePagedAndSorted() throws Exception {
        mvc.perform(get("/appliances").param("size", "5").param("sort", "price").param("dir", "desc"))
                .andExpect(model().attribute("appliances", hasSize(5)))
                .andExpect(content().string(containsString("Kang Dae")));
        mvc.perform(get("/appliances").param("size", "5").param("page", "1"))
                .andExpect(model().attribute("appliances", hasSize(2)));
        mvc.perform(get("/appliances").param("sort", "notAColumn"))
                .andExpect(status().isOk());
    }

    @Test
    void interfaceSwitchesToUkrainian() throws Exception {
        mvc.perform(get("/appliances").param("lang", "uk"))
                .andExpect(content().string(containsString("Магазин побутової техніки")));
    }

    @Test
    void fullOrderFlow() throws Exception {
        Long mercuryId = clientRepository.findByEmailIgnoreCase("mercury@gmail.com").orElseThrow().getId();
        Long phobosId = employeeRepository.findByEmailIgnoreCase("phobos@gmail.com").orElseThrow().getId();
        Long clawId = applianceByName("Claw").getId();

        MvcResult created = mvc.perform(post("/orders/add-order").with(csrf())
                        .param("clientId", mercuryId.toString()).param("employeeId", phobosId.toString()))
                .andExpect(redirectedUrlPattern("/orders/*/edit"))
                .andReturn();
        String redirect = created.getResponse().getRedirectedUrl();
        Long orderId = Long.valueOf(redirect.replaceAll("\\D+", ""));

        mvc.perform(get("/orders/" + orderId + "/choice-appliance")).andExpect(status().isOk());
        mvc.perform(post("/orders/" + orderId + "/add-into-order").with(csrf())
                        .param("ordersId", orderId.toString()).param("applianceId", clawId.toString())
                        .param("numbers", "2"))
                .andExpect(redirectedUrl("/orders/" + orderId + "/edit"));
        mvc.perform(get("/orders/" + orderId + "/edit")).andExpect(status().isOk())
                .andExpect(content().string(containsString("Claw")));

        Orders order = ordersRepository.findById(orderId).orElseThrow();
        assertThat(order.getAmount()).isEqualByComparingTo(new BigDecimal("499.98"));

        mvc.perform(post("/orders/" + orderId + "/approved").with(csrf())).andExpect(redirectedUrl("/orders"));
        assertThat(ordersRepository.findById(orderId).orElseThrow().getApproved()).isTrue();

        mvc.perform(post("/orders/" + orderId + "/add-into-order").with(csrf())
                        .param("applianceId", clawId.toString()).param("numbers", "1"))
                .andExpect(status().isConflict());
        mvc.perform(post("/orders/" + orderId + "/delete").with(csrf())).andExpect(status().isConflict());

        mvc.perform(post("/orders/" + orderId + "/unapproved").with(csrf())).andExpect(redirectedUrl("/orders"));
        Long rowId = ordersRepository.findById(orderId).orElseThrow().getOrderRowSet().iterator().next().getId();
        mvc.perform(post("/orders/" + orderId + "/rows/" + rowId + "/delete").with(csrf()))
                .andExpect(redirectedUrl("/orders/" + orderId + "/edit"));
        mvc.perform(post("/orders/" + orderId + "/delete").with(csrf())).andExpect(redirectedUrl("/orders"));
        assertThat(ordersRepository.findById(orderId)).isEmpty();
    }

    @Test
    void invalidQuantityShowsTheChoicePageWithAnError() throws Exception {
        Long mercuryId = clientRepository.findByEmailIgnoreCase("mercury@gmail.com").orElseThrow().getId();
        Long phobosId = employeeRepository.findByEmailIgnoreCase("phobos@gmail.com").orElseThrow().getId();
        Orders order = ordersRepository.save(new Orders(null,
                employeeRepository.findById(phobosId).orElseThrow(),
                clientRepository.findById(mercuryId).orElseThrow(),
                new java.util.HashSet<>(), false));

        mvc.perform(post("/orders/" + order.getId() + "/add-into-order").with(csrf())
                        .param("applianceId", applianceByName("Claw").getId().toString()).param("numbers", "0"))
                .andExpect(status().isOk())
                .andExpect(view().name("order/choiceAppliance"))
                .andExpect(model().attribute("rowError", true))
                .andExpect(content().string(containsString("Quantity must be between 1 and 1000.")));
    }

    @Test
    void clientWithOrdersCannotBeDeleted() throws Exception {
        Client mercury = clientRepository.findByEmailIgnoreCase("mercury@gmail.com").orElseThrow();
        ordersRepository.save(new Orders(null,
                employeeRepository.findByEmailIgnoreCase("phobos@gmail.com").orElseThrow(),
                mercury, new java.util.HashSet<>(), false));

        mvc.perform(post("/clients/" + mercury.getId() + "/delete").with(csrf()))
                .andExpect(status().isConflict());
    }

    private Manufacturer manufacturerByName(String name) {
        return manufacturerRepository.findAll().stream()
                .filter(m -> m.getName().equals(name)).findFirst().orElseThrow();
    }

    private Appliance applianceByName(String name) {
        return applianceRepository.findAll().stream()
                .filter(a -> a.getName().equals(name)).findFirst().orElseThrow();
    }
}
