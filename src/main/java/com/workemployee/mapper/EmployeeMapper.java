
package com.workemployee.mapper;

import org.springframework.stereotype.Component;

import com.workemployee.dto.EmployeeRequest;
import com.workemployee.dto.EmployeeResponse;
import com.workemployee.entity.Employee;

@Component
public class EmployeeMapper {

    // Convert Employee entity into EmployeeResponse DTO
    public EmployeeResponse toResponse(Employee employee) {

        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getSalary()
        );
    }

    // Convert EmployeeRequest DTO into Employee entity
    public Employee toEntity(EmployeeRequest request) {

        Employee employee = new Employee();

        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        employee.setSalary(request.getSalary());

        return employee;
    }
}
