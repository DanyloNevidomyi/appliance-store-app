package com.epam.rd.autocode.assessment.appliances.repository;

import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ApplianceRepository extends JpaRepository<Appliance, Long> {

    boolean existsByManufacturerId(Long manufacturerId);

    @Query("SELECT a FROM Appliance a "
            + "WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(a.model) LIKE LOWER(CONCAT('%', :keyword, '%')) "
            + "OR LOWER(a.manufacturer.name) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Appliance> search(@Param("keyword") String keyword, Pageable pageable);
}
