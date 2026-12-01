package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.AddRowRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.OrderLockedException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrdersRepository repository;
    @Mock
    private ApplianceRepository applianceRepository;
    @Mock
    private OrderMapper mapper;
    @InjectMocks
    private OrderServiceImpl service;

    private final Client mercury = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
    private final Employee phobos = new Employee(1L, "Phobos", "phobos@gmail.com", "hash", "sales");
    private final Appliance claw = new Appliance(10L, "Claw", Category.BIG, "CL-600", new Manufacturer(1L, "Samsung"),
            PowerType.ACCUMULATOR, "Cordless", "Vacuum cleaner", 600, new BigDecimal("249.99"));
    private Orders order;

    @BeforeEach
    void setUp() {
        order = new Orders(5L, phobos, mercury, new HashSet<>(), false);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private void loginAs(String role) {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                "user", null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    @Test
    void getAllReturnsEveryOrder() {
        OrdersResponseDTO dto = new OrdersResponseDTO();
        when(repository.findAll(any(Sort.class))).thenReturn(List.of(order));
        when(mapper.toDTO(order)).thenReturn(dto);

        assertThat(service.getAll()).containsExactly(dto);
    }

    @Test
    void getByClientEmailReturnsOnlyThatClientsOrders() {
        OrdersResponseDTO dto = new OrdersResponseDTO();
        when(repository.findAllByClientEmail("mercury@gmail.com")).thenReturn(List.of(order));
        when(mapper.toDTO(order)).thenReturn(dto);

        assertThat(service.getByClientEmail("mercury@gmail.com")).containsExactly(dto);
    }

    @Test
    void getByIdThrowsNotFoundWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .extracting("messageKey").isEqualTo("error.notFound.order");
    }

    @Test
    void getByIdReturnsDto() {
        OrdersResponseDTO dto = new OrdersResponseDTO();
        when(repository.findById(5L)).thenReturn(Optional.of(order));
        when(mapper.toDTO(order)).thenReturn(dto);

        assertThat(service.getById(5L)).isSameAs(dto);
    }

    @Test
    void createSavesNewOrder() {
        OrdersRequestDTO dto = new OrdersRequestDTO(null, 1L, 1L);
        OrdersResponseDTO created = new OrdersResponseDTO();
        when(mapper.toEntity(dto)).thenReturn(order);
        when(repository.save(order)).thenReturn(order);
        when(mapper.toDTO(order)).thenReturn(created);

        assertThat(service.create(dto)).isSameAs(created);
    }

    @Test
    void deleteRemovesPendingOrder() {
        when(repository.findById(5L)).thenReturn(Optional.of(order));

        service.deleteById(5L);

        verify(repository).delete(order);
    }

    @Test
    void deleteIsRejectedForApprovedOrder() {
        order.setApproved(true);
        when(repository.findById(5L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.deleteById(5L)).isInstanceOf(OrderLockedException.class);
        verify(repository, never()).delete(any());
    }

    @Test
    void setApprovedChangesTheFlag() {
        when(repository.findById(5L)).thenReturn(Optional.of(order));

        service.setApproved(5L, true);

        assertThat(order.getApproved()).isTrue();
        verify(repository).save(order);
    }

    @Test
    void clientAlwaysPaysTheCataloguePrice() {
        loginAs("CLIENT");
        when(repository.findById(5L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(claw));

        service.addRow(5L, new AddRowRequestDTO(10L, 2L, new BigDecimal("0.01")));

        OrderRow row = order.getOrderRowSet().iterator().next();
        assertThat(row.getAmount()).isEqualByComparingTo("249.99");
        assertThat(row.getNumber()).isEqualTo(2L);
        assertThat(order.getAmount()).isEqualByComparingTo("499.98");
    }

    @Test
    void staffMayGiveACustomPrice() {
        loginAs("EMPLOYEE");
        when(repository.findById(5L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(claw));

        service.addRow(5L, new AddRowRequestDTO(10L, 1L, new BigDecimal("199.00")));

        assertThat(order.getOrderRowSet().iterator().next().getAmount()).isEqualByComparingTo("199.00");
    }

    @Test
    void staffWithoutCustomPriceGetsCataloguePrice() {
        loginAs("ADMIN");
        when(repository.findById(5L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(claw));

        service.addRow(5L, new AddRowRequestDTO(10L, 1L, null));

        assertThat(order.getOrderRowSet().iterator().next().getAmount()).isEqualByComparingTo("249.99");
    }

    @Test
    void addingTheSameApplianceAgainIncreasesTheQuantity() {
        loginAs("CLIENT");
        order.getOrderRowSet().add(new OrderRow(20L, claw, 1L, new BigDecimal("249.99")));
        when(repository.findById(5L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(claw));

        service.addRow(5L, new AddRowRequestDTO(10L, 3L, null));

        assertThat(order.getOrderRowSet()).hasSize(1);
        assertThat(order.getOrderRowSet().iterator().next().getNumber()).isEqualTo(4L);
    }

    @Test
    void addRowCreatesRowSetWhenMissing() {
        order.setOrderRowSet(null);
        when(repository.findById(5L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(10L)).thenReturn(Optional.of(claw));

        service.addRow(5L, new AddRowRequestDTO(10L, 1L, null));

        assertThat(order.getOrderRowSet()).hasSize(1);
    }

    @Test
    void addRowIsRejectedForApprovedOrder() {
        order.setApproved(true);
        when(repository.findById(5L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.addRow(5L, new AddRowRequestDTO(10L, 1L, null)))
                .isInstanceOf(OrderLockedException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void addRowThrowsNotFoundForUnknownAppliance() {
        when(repository.findById(5L)).thenReturn(Optional.of(order));
        when(applianceRepository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.addRow(5L, new AddRowRequestDTO(77L, 1L, null)))
                .isInstanceOf(ResourceNotFoundException.class)
                .extracting("messageKey").isEqualTo("error.notFound.appliance");
    }

    @Test
    void removeRowDeletesTheLine() {
        order.getOrderRowSet().add(new OrderRow(20L, claw, 1L, new BigDecimal("249.99")));
        when(repository.findById(5L)).thenReturn(Optional.of(order));

        service.removeRow(5L, 20L);

        assertThat(order.getOrderRowSet()).isEmpty();
        verify(repository).save(order);
    }

    @Test
    void removeRowThrowsNotFoundForUnknownLine() {
        when(repository.findById(5L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.removeRow(5L, 999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .extracting("messageKey").isEqualTo("error.notFound.orderRow");
    }

    @Test
    void removeRowIsRejectedForApprovedOrder() {
        order.setApproved(true);
        when(repository.findById(5L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.removeRow(5L, 20L)).isInstanceOf(OrderLockedException.class);
    }
}
