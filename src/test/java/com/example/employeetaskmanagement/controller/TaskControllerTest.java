package com.example.employeetaskmanagement.controller;

import com.example.employeetaskmanagement.dto.PageResponse;
import com.example.employeetaskmanagement.dto.TaskResponse;
import com.example.employeetaskmanagement.exception.GlobalExceptionHandler;
import com.example.employeetaskmanagement.model.TaskStatus;
import com.example.employeetaskmanagement.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TaskService taskService;

    @Test
    void getTasksShouldFilterByStatus() throws Exception {
        TaskResponse taskResponse = new TaskResponse(
                1L,
                "Prepare sprint report",
                "Collect engineering metrics",
                TaskStatus.PENDING,
                "HIGH",
                LocalDate.now().plusDays(2),
                4L,
                "Ava Patel",
                10L,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        PageResponse<TaskResponse> pageResponse = new PageResponse<>(
                List.of(taskResponse),
                0,
                10,
                1,
                1,
                true
        );

        when(taskService.getTasks(eq(TaskStatus.PENDING), eq(0), eq(10), eq("id"), eq("asc")))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/tasks").param("status", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].status").value("PENDING"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(taskService).getTasks(TaskStatus.PENDING, 0, 10, "id", "asc");
    }

    @Test
    void createTaskShouldReturnBadRequestForInvalidPayload() throws Exception {
        String payload = """
                {
                  "title": "",
                  "description": "Test",
                  "status": "PENDING",
                  "priority": "",
                  "dueDate": "2020-01-01"
                }
                """;

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed for the request body"))
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }
}
