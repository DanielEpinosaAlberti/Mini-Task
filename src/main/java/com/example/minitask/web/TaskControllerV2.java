package com.example.minitask.web;

import com.example.minitask.domain.exceptions.TaskNotFoundException;
import com.example.minitask.dto.CreateTaskDTO;
import com.example.minitask.dto.TaskResponseDTO;
import com.example.minitask.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/v2/tasks")
public class TaskControllerV2 {

    private final TaskService service;

    public TaskControllerV2(TaskService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> create(@RequestBody CreateTaskDTO dto) {
        TaskResponseDTO created = service.createTask(dto);
        return ResponseEntity.created(URI.create("/v2/tasks/" + created.id())).body(created);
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
