package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.config.ModelMapperConfig;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceResponseDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApplianceAndOrderMapperTest {

    private final ModelMapper modelMapper = new ModelMapperConfig().modelMapper();
    private final ManufacturerRepository manufacturerRepository = mock(ManufacturerRepository.class);
    private final ClientRepository clientRepository = mock(ClientRepository.class);
    private final EmployeeRepository employeeRepository = mock(EmployeeRepository.class);

    private final ApplianceMapper applianceMapper = new ApplianceMapper(modelMapper, manufacturerRepository);
    private final OrderMapper orderMapper = new OrderMapper(clientRepository, employeeRepository,
            new ClientMapper(modelMapper), new EmployeeMapper(modelMapper), applianceMapper);

    private final Manufacturer samsung = new Manufacturer(1L, "Samsung");
    private final Appliance claw = new Appliance(10L, "Claw", Category.BIG, "CL-600", samsung,
            PowerType.ACCUMULATOR, "Cordless", "Vacuum cleaner", 600, new BigDecimal("249.99"));

    @Test
    void applianceFormIsTurnedIntoEntityWithRealManufacturer() {
        when(manufacturerRepository.findById(1L)).thenReturn(Optional.of(samsung));
        ApplianceRequestDTO dto = new ApplianceRequestDTO(null, "Ecu", Category.SMALL, "EC-1", 1L,
                PowerType.AC220, "3 speeds", "Blender", 800, new BigDecimal("59.50"));

        Appliance entity = applianceMapper.toEntity(dto);

        assertThat(entity.getId()).isNull();
        assertThat(entity.getManufacturer()).isSameAs(samsung);
        assertThat(entity.getCategory()).isEqualTo(Category.SMALL);
        assertThat(entity.getPrice()).isEqualByComparingTo("59.50");
    }

    @Test
    void unknownManufacturerIdIsRejected() {
        when(manufacturerRepository.findById(42L)).thenReturn(Optional.empty());
        ApplianceRequestDTO dto = new ApplianceRequestDTO();
        dto.setManufacturerId(42L);

        assertThatThrownBy(() -> applianceMapper.toEntity(dto)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void applianceEntityIsTurnedIntoDtoWithNestedManufacturer() {
        ApplianceResponseDTO dto = applianceMapper.toDTO(claw);

        assertThat(dto.getId()).isEqualTo(10L);
        assertThat(dto.getName()).isEqualTo("Claw");
        assertThat(dto.getPowerType()).isEqualTo(PowerType.ACCUMULATOR);
        assertThat(dto.getManufacturer().getName()).isEqualTo("Samsung");
        assertThat(dto.getPrice()).isEqualByComparingTo("249.99");
    }

    @Test
    void applianceEditFormContainsManufacturerId() {
        ApplianceRequestDTO form = applianceMapper.toRequestDTO(claw);

        assertThat(form.getId()).isEqualTo(10L);
        assertThat(form.getManufacturerId()).isEqualTo(1L);
        assertThat(form.getPower()).isEqualTo(600);
    }

    @Test
    void newOrderLinksClientAndEmployeeAndStartsUnapproved() {
        Client mercury = new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111");
        Employee phobos = new Employee(2L, "Phobos", "phobos@gmail.com", "hash", "sales");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(mercury));
        when(employeeRepository.findById(2L)).thenReturn(Optional.of(phobos));

        Orders order = orderMapper.toEntity(new OrdersRequestDTO(null, 1L, 2L));

        assertThat(order.getClient()).isSameAs(mercury);
        assertThat(order.getEmployee()).isSameAs(phobos);
        assertThat(order.getApproved()).isFalse();
        assertThat(order.getOrderRowSet()).isEmpty();
    }

    @Test
    void newOrderWithUnknownClientIsRejected() {
        when(clientRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderMapper.toEntity(new OrdersRequestDTO(null, 9L, 2L)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void orderDtoContainsSortedRowsAndTotals() {
        Appliance halo = new Appliance(11L, "Halo", Category.BIG, "HL-300", samsung,
                PowerType.AC220, "20 L", "Microwave", 300, new BigDecimal("119.00"));
        Set<OrderRow> rows = new HashSet<>(List.of(
                new OrderRow(2L, halo, 1L, new BigDecimal("119.00")),
                new OrderRow(1L, claw, 2L, new BigDecimal("249.99"))));
        Orders order = new Orders(5L,
                new Employee(2L, "Phobos", "phobos@gmail.com", "hash", "sales"),
                new Client(1L, "Mercury", "mercury@gmail.com", "hash", "5326-1111"),
                rows, true);

        OrdersResponseDTO dto = orderMapper.toDTO(order);

        assertThat(dto.getId()).isEqualTo(5L);
        assertThat(dto.isApproved()).isTrue();
        assertThat(dto.getClient().getName()).isEqualTo("Mercury");
        assertThat(dto.getEmployee().getName()).isEqualTo("Phobos");
        assertThat(dto.getRows()).extracting("id").containsExactly(1L, 2L);
        assertThat(dto.getRows().get(0).getTotal()).isEqualByComparingTo("499.98");
        assertThat(dto.getAmount()).isEqualByComparingTo("618.98");
    }
}
