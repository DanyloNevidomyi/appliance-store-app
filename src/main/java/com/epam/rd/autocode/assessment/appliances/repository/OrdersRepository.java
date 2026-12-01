package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface OrdersRepository extends JpaRepository<Orders, Long> {

    @Query("SELECT o FROM Orders o WHERE LOWER(o.client.email) = LOWER(:email) ORDER BY o.id")
    List<Orders> findAllByClientEmail(@Param("email") String email);

    boolean existsByIdAndClientEmailIgnoreCase(Long id, String email);

    boolean existsByClientId(Long clientId);

    boolean existsByEmployeeId(Long employeeId);
}
