package com.example.minitask.web;

import com.example.minitask.domain.exceptions.TaskNotFoundException;
import com.example.minitask.dto.CreateTaskDTO;
import com.example.minitask.dto.TaskResponseDTO;
import com.example.minitask.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1/tasks")
public class TaskControllerV1 {

    private final TaskService service;

    public TaskControllerV1(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> create(@RequestBody CreateTaskDTO dto) {
        return ResponseEntity.ok(service.createTask(dto));
    }

    @GetMapping
    public List<TaskResponseDTO> list(@RequestParam(name = "done", required = false) Boolean done) {
        return service.listTasks(done);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> get(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(service.getTask(id));
        } catch (TaskNotFoundException ex) {
            return ResponseEntity.notFound().build();
        }
    }
}
