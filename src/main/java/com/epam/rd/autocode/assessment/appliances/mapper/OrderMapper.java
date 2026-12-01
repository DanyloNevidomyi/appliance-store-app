package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.dto.OrderRowResponseDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class OrderMapper {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final ClientMapper clientMapper;
    private final EmployeeMapper employeeMapper;
    private final ApplianceMapper applianceMapper;

    public Orders toEntity(OrdersRequestDTO dto) {
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("error.notFound.client", dto.getClientId()));
        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException("error.notFound.employee", dto.getEmployeeId()));
        return new Orders(null, employee, client, new HashSet<>(), false);
    }

    public OrdersResponseDTO toDTO(Orders order) {
        Set<OrderRow> rowSet = order.getOrderRowSet() == null ? Set.of() : order.getOrderRowSet();
        List<OrderRowResponseDTO> rows = rowSet.stream()
                .sorted(Comparator.comparing(OrderRow::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toRowDTO)
                .toList();
        return new OrdersResponseDTO(
                order.getId(),
                order.getClient() == null ? null : clientMapper.toDTO(order.getClient()),
                order.getEmployee() == null ? null : employeeMapper.toDTO(order.getEmployee()),
                Boolean.TRUE.equals(order.getApproved()),
                order.getAmount(),
                rows);
    }

    private OrderRowResponseDTO toRowDTO(OrderRow row) {
        BigDecimal unitPrice = Objects.requireNonNullElse(row.getAmount(), BigDecimal.ZERO);
        long quantity = Objects.requireNonNullElse(row.getNumber(), 0L);
        return new OrderRowResponseDTO(
                row.getId(),
                row.getAppliance() == null ? null : applianceMapper.toDTO(row.getAppliance()),
                row.getNumber(),
                row.getAmount(),
                unitPrice.multiply(BigDecimal.valueOf(quantity)));
    }
}
