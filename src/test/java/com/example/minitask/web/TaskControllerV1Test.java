package com.example.minitask.web;

import com.example.minitask.domain.exceptions.TaskNotFoundException;
import com.example.minitask.dto.TaskResponseDTO;
import com.example.minitask.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskControllerV1.class)
class TaskControllerV1Test {

    @Autowired MockMvc mvc;
    @MockitoBean TaskService service;

    @Test
    void createsTask() throws Exception {
        when(service.createTask(any())).thenReturn(new TaskResponseDTO(1L, "Comprar pan", false));

        mvc.perform(post("/v1/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Comprar pan\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Comprar pan"))
                .andExpect(jsonPath("$.done").value(false));
    }

    @Test
    void listsTasks() throws Exception {
        when(service.listTasks(null)).thenReturn(List.of(new TaskResponseDTO(1L, "Tarea para listar", false)));

        mvc.perform(get("/v1/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title").value("Tarea para listar"));
    }

    @Test
    void filtersByDone() throws Exception {
        when(service.listTasks(false)).thenReturn(List.of(new TaskResponseDTO(1L, "Pendiente", false)));

        mvc.perform(get("/v1/tasks").param("done", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].done").value(false));
    }

    @Test
    void getsExistingTask() throws Exception {
        when(service.getTask(17L)).thenReturn(new TaskResponseDTO(17L, "Tarea consultable", false));

        mvc.perform(get("/v1/tasks/17"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(17))
                .andExpect(jsonPath("$.title").value("Tarea consultable"));
    }

    @Test
    void missingTaskReturns404() throws Exception {
        when(service.getTask(999L)).thenThrow(new TaskNotFoundException(999L));

        mvc.perform(get("/v1/tasks/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string(""));
    }
}
