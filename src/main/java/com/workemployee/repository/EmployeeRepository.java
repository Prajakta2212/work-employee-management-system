
package com.workemployee.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.workemployee.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

	

List<Employee> findByDepartmentIgnoreCase(String department);


Page<Employee> findByDepartmentIgnoreCase(
        String department,
        Pageable pageable
);

}
