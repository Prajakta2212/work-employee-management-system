
package com.workemployee.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.workemployee.dto.EmployeeRequest;
import com.workemployee.dto.EmployeeResponse;
import com.workemployee.entity.Employee;
import com.workemployee.exception.EmployeeNotFoundException;
import com.workemployee.mapper.EmployeeMapper;
import com.workemployee.repository.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeService employeeService;

    // TEST 1: GET EMPLOYEE BY ID
    @Test
    void getEmployeeById_shouldReturnEmployee() {

        Employee employee = createEmployee(1L);
        EmployeeResponse response = createResponse(1L);

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        EmployeeResponse result =
                employeeService.getEmployeeById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Rahul", result.getFirstName());
    }

    // TEST 2: EMPLOYEE NOT FOUND
    @Test
    void getEmployeeById_shouldThrowExceptionWhenEmployeeNotFound() {

        when(employeeRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.getEmployeeById(999L)
        );
    }

    // TEST 3: CREATE EMPLOYEE
    @Test
    void createEmployee_shouldSaveAndReturnEmployee() {

        EmployeeRequest request = createRequest();
        Employee employee = createEmployee(2L);
        EmployeeResponse response = createResponse(2L);

        when(employeeMapper.toEntity(request))
                .thenReturn(employee);

        when(employeeRepository.save(employee))
                .thenReturn(employee);

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        EmployeeResponse result =
                employeeService.createEmployee(request);

        assertEquals(2L, result.getId());
        assertEquals("Rahul", result.getFirstName());

        verify(employeeRepository).save(employee);
    }

    // TEST 4: UPDATE EMPLOYEE
    @Test
    void updateEmployee_shouldUpdateAndReturnEmployee() {

        EmployeeRequest request = createRequest();
        Employee employee = createEmployee(2L);
        EmployeeResponse response = createResponse(2L);

        when(employeeRepository.findById(2L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.save(employee))
                .thenReturn(employee);

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        EmployeeResponse result =
                employeeService.updateEmployee(2L, request);

        assertEquals(2L, result.getId());
        assertEquals("Rahul", result.getFirstName());

        verify(employeeRepository).save(employee);
    }

    // TEST 5: DELETE EMPLOYEE
    @Test
    void deleteEmployee_shouldDeleteEmployee() {

        when(employeeRepository.existsById(2L))
                .thenReturn(true);

        employeeService.deleteEmployee(2L);

        verify(employeeRepository).deleteById(2L);
    }

    // TEST 6: DELETE EMPLOYEE NOT FOUND
    @Test
    void deleteEmployee_shouldThrowExceptionWhenEmployeeNotFound() {

        when(employeeRepository.existsById(999L))
                .thenReturn(false);

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.deleteEmployee(999L)
        );
    }

    // TEST 7: GET ALL EMPLOYEES
    @Test
    void getAllEmployees_shouldReturnAllEmployees() {

        Employee employee = createEmployee(1L);
        EmployeeResponse response = createResponse(1L);

        when(employeeRepository.findAll())
                .thenReturn(List.of(employee));

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        List<EmployeeResponse> result =
                employeeService.getAllEmployees();

        assertEquals(1, result.size());
        assertEquals("Rahul", result.get(0).getFirstName());
    }

    // TEST 8: SEARCH BY DEPARTMENT
    @Test
    void searchByDepartment_shouldReturnMatchingEmployees() {

        Employee employee = createEmployee(1L);
        EmployeeResponse response = createResponse(1L);

        when(employeeRepository.findByDepartmentIgnoreCase("IT"))
                .thenReturn(List.of(employee));

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        List<EmployeeResponse> result =
                employeeService.searchByDepartment("IT");

        assertEquals(1, result.size());
        assertEquals("IT", result.get(0).getDepartment());
    }

    // TEST 9: PAGINATION
    @Test
    void getAllEmployees_shouldReturnPaginatedEmployees() {

        Employee employee = createEmployee(1L);
        EmployeeResponse response = createResponse(1L);

        Page<Employee> employeePage = new PageImpl<>(
                List.of(employee),
                PageRequest.of(0, 5, Sort.by("id").ascending()),
                1
        );

        when(employeeRepository.findAll(
                PageRequest.of(0, 5, Sort.by("id").ascending())
        )).thenReturn(employeePage);

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        Page<EmployeeResponse> result =
                employeeService.getAllEmployees(0, 5);

        assertEquals(1, result.getTotalElements());
        assertEquals("Rahul",
                result.getContent().get(0).getFirstName());
    }

    // TEST 10: SORTING
    @Test
    void getAllEmployeesSorted_shouldReturnSortedEmployees() {

        Employee employee = createEmployee(1L);
        EmployeeResponse response = createResponse(1L);

        Page<Employee> employeePage = new PageImpl<>(
                List.of(employee),
                PageRequest.of(
                        0, 5, Sort.by("salary").descending()
                ),
                1
        );

        when(employeeRepository.findAll(
                PageRequest.of(
                        0, 5, Sort.by("salary").descending()
                )
        )).thenReturn(employeePage);

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        Page<EmployeeResponse> result =
                employeeService.getAllEmployeesSorted(
                        0, 5, "salary", "desc"
                );

        assertEquals(1, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).getId());
    }

    // TEST 11: FILTER + PAGINATION + SORTING
    @Test
    void filterEmployees_shouldReturnFilteredEmployees() {

        Employee employee = createEmployee(1L);
        EmployeeResponse response = createResponse(1L);

        Page<Employee> employeePage = new PageImpl<>(
                List.of(employee),
                PageRequest.of(
                        0, 5, Sort.by("id").ascending()
                ),
                1
        );

        when(employeeRepository.findByDepartmentIgnoreCase(
                "IT",
                PageRequest.of(0, 5, Sort.by("id").ascending())
        )).thenReturn(employeePage);

        when(employeeMapper.toResponse(employee))
                .thenReturn(response);

        Page<EmployeeResponse> result =
                employeeService.filterEmployees(
                        "IT", 0, 5, "id", "asc"
                );

        assertEquals(1, result.getTotalElements());
        assertEquals("IT",
                result.getContent().get(0).getDepartment());
    }

    // HELPER METHODS

    private EmployeeRequest createRequest() {

        EmployeeRequest request = new EmployeeRequest();

        request.setFirstName("Rahul");
        request.setLastName("Sharma");
        request.setEmail("rahul@example.com");
        request.setDepartment("IT");
        request.setSalary(45000.0);

        return request;
    }

    private Employee createEmployee(Long id) {

        Employee employee = new Employee();

        employee.setId(id);
        employee.setFirstName("Rahul");
        employee.setLastName("Sharma");
        employee.setEmail("rahul@example.com");
        employee.setDepartment("IT");
        employee.setSalary(45000.0);

        return employee;
    }

    private EmployeeResponse createResponse(Long id) {

        return new EmployeeResponse(
                id,
                "Rahul",
                "Sharma",
                "rahul@example.com",
                "IT",
                45000.0
        );
    }
}
