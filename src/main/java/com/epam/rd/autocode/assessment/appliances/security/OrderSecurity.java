package com.epam.rd.autocode.assessment.appliances.security;

import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

// name must match @orderSecurity in @PreAuthorize
@Component("orderSecurity")
@RequiredArgsConstructor
public class OrderSecurity {

    private final OrdersRepository ordersRepository;
    private final ClientRepository clientRepository;

    public boolean isOwner(Long orderId, Authentication authentication) {
        return orderId != null && authentication != null
                && ordersRepository.existsByIdAndClientEmailIgnoreCase(orderId, authentication.getName());
    }

    public boolean isSelf(Long clientId, Authentication authentication) {
        return clientId != null && authentication != null
                && clientRepository.findById(clientId)
                        .map(client -> client.getEmail().equalsIgnoreCase(authentication.getName()))
                        .orElse(false);
    }
}
