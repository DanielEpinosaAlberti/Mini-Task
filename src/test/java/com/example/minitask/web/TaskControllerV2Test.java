package com.example.minitask.web;

import com.example.minitask.dto.TaskResponseDTO;
import com.example.minitask.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskControllerV2.class)
class TaskControllerV2Test {

    @Autowired MockMvc mvc;
    @MockitoBean TaskService service;

    @Test
    void createsTaskWith201AndLocation() throws Exception {
        when(service.createTask(any())).thenReturn(new TaskResponseDTO(99L, "Tarea creada en V2", false));

        mvc.perform(post("/v2/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Tarea creada en V2\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/v2/tasks/99"))
                .andExpect(jsonPath("$.id").value(99))
                .andExpect(jsonPath("$.title").value("Tarea creada en V2"))
                .andExpect(jsonPath("$.done").value(false));
    }
}
