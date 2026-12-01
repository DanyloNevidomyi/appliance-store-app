package com.epam.rd.autocode.assessment.appliances.mapper;

import com.epam.rd.autocode.assessment.appliances.config.ModelMapperConfig;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ClientResponseDTO;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeResponseDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerRequestDTO;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerResponseDTO;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import static org.assertj.core.api.Assertions.assertThat;

class SimpleMappersTest {

    private final ModelMapper modelMapper = new ModelMapperConfig().modelMapper();
    private final ManufacturerMapper manufacturerMapper = new ManufacturerMapper(modelMapper);
    private final ClientMapper clientMapper = new ClientMapper(modelMapper);
    private final EmployeeMapper employeeMapper = new EmployeeMapper(modelMapper);

    @Test
    void manufacturerRoundTrip() {
        Manufacturer entity = manufacturerMapper.toEntity(new ManufacturerRequestDTO(99L, "Bosch"));
        assertThat(entity.getId()).isNull();
        assertThat(entity.getName()).isEqualTo("Bosch");

        Manufacturer stored = new Manufacturer(3L, "Bosch");
        ManufacturerResponseDTO dto = manufacturerMapper.toDTO(stored);
        assertThat(dto.getId()).isEqualTo(3L);
        assertThat(dto.getName()).isEqualTo("Bosch");

        ManufacturerRequestDTO form = manufacturerMapper.toRequestDTO(stored);
        assertThat(form.getId()).isEqualTo(3L);

        manufacturerMapper.updateEntity(new ManufacturerRequestDTO(3L, "Bosch GmbH"), stored);
        assertThat(stored.getName()).isEqualTo("Bosch GmbH");
    }

    @Test
    void clientMappingNeverCopiesThePassword() {
        Client entity = clientMapper.toEntity(
                new ClientRequestDTO(5L, "Pluto", "pluto@gmail.com", "Secret123!", "1111-2222"));
        assertThat(entity.getId()).isNull();
        assertThat(entity.getPassword()).isNull();
        assertThat(entity.getEmail()).isEqualTo("pluto@gmail.com");
        assertThat(entity.getCard()).isEqualTo("1111-2222");

        Client stored = new Client(1L, "Mercury", "mercury@gmail.com", "HASH", "5326-1111");
        ClientResponseDTO dto = clientMapper.toDTO(stored);
        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Mercury");
        assertThat(dto.getCard()).isEqualTo("5326-1111");

        ClientRequestDTO form = clientMapper.toRequestDTO(stored);
        assertThat(form.getId()).isEqualTo(1L);
        assertThat(form.getPassword()).isNull();

        clientMapper.updateEntity(new ClientRequestDTO(1L, "Mercury 2", "m2@gmail.com", "", "1234-5678"), stored);
        assertThat(stored.getName()).isEqualTo("Mercury 2");
        assertThat(stored.getEmail()).isEqualTo("m2@gmail.com");
        assertThat(stored.getCard()).isEqualTo("1234-5678");
        assertThat(stored.getPassword()).isEqualTo("HASH");
    }

    @Test
    void employeeMappingNeverCopiesThePassword() {
        Employee entity = employeeMapper.toEntity(
                new EmployeeRequestDTO(5L, "Titan", "titan@gmail.com", "Secret123!", "sales"));
        assertThat(entity.getId()).isNull();
        assertThat(entity.getPassword()).isNull();
        assertThat(entity.getDepartment()).isEqualTo("sales");

        Employee stored = new Employee(2L, "Moon", "moon@gmail.com", "HASH", "sales");
        EmployeeResponseDTO dto = employeeMapper.toDTO(stored);
        assertThat(dto.getId()).isEqualTo(2L);
        assertThat(dto.getDepartment()).isEqualTo("sales");

        EmployeeRequestDTO form = employeeMapper.toRequestDTO(stored);
        assertThat(form.getPassword()).isNull();
        assertThat(form.getEmail()).isEqualTo("moon@gmail.com");

        employeeMapper.updateEntity(new EmployeeRequestDTO(2L, "Moon", "moon@gmail.com", null, "security"), stored);
        assertThat(stored.getDepartment()).isEqualTo("security");
        assertThat(stored.getPassword()).isEqualTo("HASH");
    }
}
