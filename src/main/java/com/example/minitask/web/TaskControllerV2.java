package com.example.minitask.web;

import com.example.minitask.domain.SimpleTask;
import com.example.minitask.dto.CreateTaskDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/v2/tasks")
public class TaskControllerV2 {

    private final List<SimpleTask> tasks = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @PostMapping
    public ResponseEntity<SimpleTask> create(@RequestBody CreateTaskDTO dto) {
        SimpleTask task = new SimpleTask(nextId.getAndIncrement(), dto.title());
        tasks.add(task);
        return ResponseEntity.created(URI.create("/v2/tasks/" + task.getId())).body(task);
    }

    @GetMapping
    public List<SimpleTask> list() {
        return tasks;
    }

    @GetMapping("/{id}")
    public ResponseEntity<SimpleTask> get(@PathVariable("id") Long id) {
        return tasks.stream()
                .filter(task -> task.getId().equals(id))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
