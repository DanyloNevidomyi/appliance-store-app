package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.AddRowRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.OrdersResponseDTO;
import com.epam.rd.autocode.assessment.appliances.exception.OrderLockedException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.mapper.OrderMapper;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.security.Roles;
import com.epam.rd.autocode.assessment.appliances.security.SecurityUtils;
import com.epam.rd.autocode.assessment.appliances.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {

    private static final String STAFF_OR_OWNER =
            Roles.STAFF_ONLY + " or @orderSecurity.isOwner(#id, authentication)";
    private static final String STAFF_OR_ORDER_OWNER =
            Roles.STAFF_ONLY + " or @orderSecurity.isOwner(#orderId, authentication)";

    private final OrdersRepository repository;
    private final ApplianceRepository applianceRepository;
    private final OrderMapper mapper;

    @Override
    @PreAuthorize(Roles.STAFF_ONLY)
    public List<OrdersResponseDTO> getAll() {
        return repository.findAll(Sort.by("id")).stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    @PreAuthorize(Roles.STAFF_ONLY + " or #email.equalsIgnoreCase(authentication.name)")
    public List<OrdersResponseDTO> getByClientEmail(String email) {
        return repository.findAllByClientEmail(email).stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Override
    @PreAuthorize(STAFF_OR_OWNER)
    public OrdersResponseDTO getById(Long id) {
        return mapper.toDTO(findEntity(id));
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY + " or @orderSecurity.isSelf(#dto.clientId, authentication)")
    @Loggable("Order created")
    public OrdersResponseDTO create(OrdersRequestDTO dto) {
        return mapper.toDTO(repository.save(mapper.toEntity(dto)));
    }

    @Override
    @Transactional
    @PreAuthorize(STAFF_OR_OWNER)
    @Loggable("Order deleted")
    public void deleteById(Long id) {
        Orders order = findEntity(id);
        assertNotApproved(order);
        repository.delete(order);
    }

    @Override
    @Transactional
    @PreAuthorize(Roles.STAFF_ONLY)
    @Loggable("Order approval changed")
    public void setApproved(Long id, boolean approved) {
        Orders order = findEntity(id);
        order.setApproved(approved);
        repository.save(order);
    }

    @Override
    @Transactional
    @PreAuthorize(STAFF_OR_ORDER_OWNER)
    @Loggable("Appliance added to order")
    public void addRow(Long orderId, AddRowRequestDTO dto) {
        Orders order = findEntity(orderId);
        assertNotApproved(order);
        Appliance appliance = applianceRepository.findById(dto.getApplianceId())
                .orElseThrow(() -> new ResourceNotFoundException("error.notFound.appliance", dto.getApplianceId()));

        // client always gets catalogue price, even if he sends price= in the request by hand
        BigDecimal unitPrice = SecurityUtils.currentUserIsStaff() && dto.getPrice() != null
                ? dto.getPrice()
                : appliance.getPrice();

        if (order.getOrderRowSet() == null) {
            order.setOrderRowSet(new HashSet<>());
        }
        order.getOrderRowSet().stream()
                .filter(row -> row.getAppliance() != null && Objects.equals(row.getAppliance().getId(), appliance.getId()))
                .findFirst()
                .ifPresentOrElse(
                        existing -> {
                            existing.setNumber(existing.getNumber() + dto.getNumbers());
                            existing.setAmount(unitPrice);
                        },
                        () -> order.getOrderRowSet().add(new OrderRow(null, appliance, dto.getNumbers(), unitPrice)));
        repository.save(order);
    }

    @Override
    @Transactional
    @PreAuthorize(STAFF_OR_ORDER_OWNER)
    @Loggable("Appliance removed from order")
    public void removeRow(Long orderId, Long rowId) {
        Orders order = findEntity(orderId);
        assertNotApproved(order);
        boolean removed = order.getOrderRowSet() != null
                && order.getOrderRowSet().removeIf(row -> Objects.equals(row.getId(), rowId));
        if (!removed) {
            throw new ResourceNotFoundException("error.notFound.orderRow", rowId);
        }
        repository.save(order); // orphanRemoval deletes the row from db
    }

    private Orders findEntity(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("error.notFound.order", id));
    }

    private void assertNotApproved(Orders order) {
        // approved = locked, staff has to unapprove first
        if (Boolean.TRUE.equals(order.getApproved())) {
            throw new OrderLockedException(order.getId());
        }
    }
}
