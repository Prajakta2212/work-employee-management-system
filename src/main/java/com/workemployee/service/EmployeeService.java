
package com.workemployee.service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.workemployee.dto.EmployeeRequest;
import com.workemployee.dto.EmployeeResponse;
import com.workemployee.entity.Employee;
import com.workemployee.exception.EmployeeNotFoundException;
import com.workemployee.mapper.EmployeeMapper;
import com.workemployee.repository.EmployeeRepository;

@Service
public class EmployeeService {

    private final EmployeeMapper employeeMapper;
    private final EmployeeRepository employeeRepository;

    // Allowed sorting fields
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "firstName",
            "lastName",
            "email",
            "department",
            "salary"
    );

    // Pagination limits
    private static final int MAX_PAGE_SIZE = 100;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            EmployeeMapper employeeMapper) {

        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
    }

    // VALIDATE PAGINATION
    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page number cannot be negative"
            );
        }

        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100"
            );
        }
    }

    // VALIDATE SORTING
    private Sort validateSorting(String sortBy, String direction) {

        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new IllegalArgumentException(
                    "Invalid sort field. Allowed fields: " + ALLOWED_SORT_FIELDS
            );
        }

        if (direction == null ||
                !(direction.equalsIgnoreCase("asc")
                || direction.equalsIgnoreCase("desc"))) {

            throw new IllegalArgumentException(
                    "Invalid sort direction. Use asc or desc"
            );
        }

        return direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
    }

    // CREATE EMPLOYEE
    public EmployeeResponse createEmployee(EmployeeRequest request) {

        Employee employee = employeeMapper.toEntity(request);

        Employee savedEmployee = employeeRepository.save(employee);

        return employeeMapper.toResponse(savedEmployee);
    }

    // GET ALL EMPLOYEES
    public List<EmployeeResponse> getAllEmployees() {

        return employeeRepository.findAll()
                .stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());
    }

    // GET EMPLOYEE BY ID
    public EmployeeResponse getEmployeeById(Long id) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with ID: " + id
                ));

        return employeeMapper.toResponse(employee);
    }

    // UPDATE EMPLOYEE
    public EmployeeResponse updateEmployee(
            Long id,
            EmployeeRequest request) {

        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(
                        "Employee not found with ID: " + id
                ));

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        employee.setSalary(request.getSalary());

        Employee updatedEmployee = employeeRepository.save(employee);

        return employeeMapper.toResponse(updatedEmployee);
    }

    // DELETE EMPLOYEE
    public void deleteEmployee(Long id) {

        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException(
                    "Employee not found with ID: " + id
            );
        }

        employeeRepository.deleteById(id);
    }

    // SEARCH BY DEPARTMENT
    public List<EmployeeResponse> searchByDepartment(String department) {

        return employeeRepository
                .findByDepartmentIgnoreCase(department)
                .stream()
                .map(employeeMapper::toResponse)
                .collect(Collectors.toList());
    }

    // PAGINATION
    public Page<EmployeeResponse> getAllEmployees(int page, int size) {

        validatePagination(page, size);

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").ascending()
        );

        return employeeRepository.findAll(pageable)
                .map(employeeMapper::toResponse);
    }

    // SORTING
    public Page<EmployeeResponse> getAllEmployeesSorted(
            int page,
            int size,
            String sortBy,
            String direction) {

        validatePagination(page, size);

        Sort sort = validateSorting(sortBy, direction);

        Pageable pageable = PageRequest.of(page, size, sort);

        return employeeRepository.findAll(pageable)
                .map(employeeMapper::toResponse);
    }

    // SEARCH + PAGINATION + SORTING
    public Page<EmployeeResponse> filterEmployees(
            String department,
            int page,
            int size,
            String sortBy,
            String direction) {

        validatePagination(page, size);

        Sort sort = validateSorting(sortBy, direction);

        Pageable pageable = PageRequest.of(page, size, sort);

        return employeeRepository
                .findByDepartmentIgnoreCase(department, pageable)
                .map(employeeMapper::toResponse);
    }
}
