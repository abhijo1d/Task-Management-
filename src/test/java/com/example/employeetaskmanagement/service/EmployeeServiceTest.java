package com.example.employeetaskmanagement.service;

import com.example.employeetaskmanagement.dto.EmployeeRequest;
import com.example.employeetaskmanagement.dto.EmployeeResponse;
import com.example.employeetaskmanagement.exception.BusinessException;
import com.example.employeetaskmanagement.model.Department;
import com.example.employeetaskmanagement.model.Employee;
import com.example.employeetaskmanagement.repository.EmployeeRepository;
import com.example.employeetaskmanagement.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private DepartmentService departmentService;

    @InjectMocks
    private EmployeeService employeeService;

    private Department department;

    @BeforeEach
    void setUp() {
        department = new Department("Engineering", "Platform team");
        department.setId(10L);
    }

    @Test
    void createEmployeeShouldPersistWhenEmailIsUnique() {
        EmployeeRequest request = new EmployeeRequest(
                "Ava",
                "Patel",
                "ava.patel@example.com",
                "Backend Engineer",
                10L
        );

        when(employeeRepository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(departmentService.findDepartment(10L)).thenReturn(department);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee employee = invocation.getArgument(0);
            employee.setId(1L);
            return employee;
        });

        EmployeeResponse response = employeeService.createEmployee(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.departmentName()).isEqualTo("Engineering");
        assertThat(response.email()).isEqualTo("ava.patel@example.com");
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void createEmployeeShouldRejectDuplicateEmail() {
        EmployeeRequest request = new EmployeeRequest(
                "Ava",
                "Patel",
                "ava.patel@example.com",
                "Backend Engineer",
                10L
        );

        when(employeeRepository.existsByEmailIgnoreCase(request.email())).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("An employee with the same email already exists");
    }

    @Test
    void deleteEmployeeShouldRejectWhenTasksAreAssigned() {
        when(employeeRepository.existsById(5L)).thenReturn(true);
        when(taskRepository.existsByEmployeeId(5L)).thenReturn(true);

        assertThatThrownBy(() -> employeeService.deleteEmployee(5L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Employee cannot be deleted while tasks are assigned");
    }
}
