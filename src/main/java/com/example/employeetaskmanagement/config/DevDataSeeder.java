package com.example.employeetaskmanagement.config;

import com.example.employeetaskmanagement.model.Department;
import com.example.employeetaskmanagement.model.Employee;
import com.example.employeetaskmanagement.model.Task;
import com.example.employeetaskmanagement.model.TaskStatus;
import com.example.employeetaskmanagement.repository.DepartmentRepository;
import com.example.employeetaskmanagement.repository.EmployeeRepository;
import com.example.employeetaskmanagement.repository.TaskRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.util.List;

@Configuration
@Profile("dev")
public class DevDataSeeder {

    @Bean
    CommandLineRunner seedDevData(
            DepartmentRepository departmentRepository,
            EmployeeRepository employeeRepository,
            TaskRepository taskRepository
    ) {
        return args -> {
            if (departmentRepository.count() > 0 || employeeRepository.count() > 0 || taskRepository.count() > 0) {
                return;
            }

            Department engineering = departmentRepository.save(new Department(
                    "Engineering",
                    "Builds and maintains the product platform"
            ));
            Department humanResources = departmentRepository.save(new Department(
                    "Human Resources",
                    "Supports hiring, onboarding, and employee wellbeing"
            ));
            Department finance = departmentRepository.save(new Department(
                    "Finance",
                    "Manages budgets, payroll, and financial operations"
            ));

            Employee ava = buildEmployee("Ava", "Patel", "ava.patel@example.com", "Backend Engineer", engineering);
            Employee rohan = buildEmployee("Rohan", "Mehta", "rohan.mehta@example.com", "Frontend Engineer", engineering);
            Employee sneha = buildEmployee("Sneha", "Iyer", "sneha.iyer@example.com", "HR Specialist", humanResources);
            Employee arjun = buildEmployee("Arjun", "Shah", "arjun.shah@example.com", "Finance Analyst", finance);
            Employee niya = buildEmployee("Niya", "Verma", "niya.verma@example.com", "QA Engineer", engineering);

            employeeRepository.saveAll(List.of(ava, rohan, sneha, arjun, niya));

            taskRepository.saveAll(List.of(
                    buildTask(
                            "Build employee search endpoint",
                            "Add filtering and pagination support for employee lookups",
                            TaskStatus.IN_PROGRESS,
                            "HIGH",
                            LocalDate.now().plusDays(3),
                            ava
                    ),
                    buildTask(
                            "Implement dashboard UI",
                            "Create the first version of the manager dashboard",
                            TaskStatus.PENDING,
                            "MEDIUM",
                            LocalDate.now().plusDays(5),
                            rohan
                    ),
                    buildTask(
                            "Prepare onboarding checklist",
                            "Finalize onboarding checklist for new engineering hires",
                            TaskStatus.COMPLETED,
                            "MEDIUM",
                            LocalDate.now().plusDays(1),
                            sneha
                    ),
                    buildTask(
                            "Review monthly payroll",
                            "Validate payroll adjustments before finance approval",
                            TaskStatus.PENDING,
                            "HIGH",
                            LocalDate.now().plusDays(2),
                            arjun
                    ),
                    buildTask(
                            "Regression test task APIs",
                            "Run API regression scenarios for task status updates",
                            TaskStatus.IN_PROGRESS,
                            "HIGH",
                            LocalDate.now().plusDays(4),
                            niya
                    ),
                    buildTask(
                            "Document error responses",
                            "Write API examples for validation and not-found responses",
                            TaskStatus.PENDING,
                            "LOW",
                            LocalDate.now().plusDays(6),
                            null
                    )
            ));
        };
    }

    private Employee buildEmployee(
            String firstName,
            String lastName,
            String email,
            String jobTitle,
            Department department
    ) {
        Employee employee = new Employee();
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setJobTitle(jobTitle);
        employee.setDepartment(department);
        return employee;
    }

    private Task buildTask(
            String title,
            String description,
            TaskStatus status,
            String priority,
            LocalDate dueDate,
            Employee employee
    ) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);
        task.setStatus(status);
        task.setPriority(priority);
        task.setDueDate(dueDate);
        task.setEmployee(employee);
        return task;
    }
}
