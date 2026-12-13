package com.example.minitask.repository;

import com.example.minitask.domain.Task;
import org.springframework.stereotype.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Long, Task> byId = new LinkedHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @Override
    public Task save(Task task) {
        if (task.getId() == null) {
            task.setId(nextId.getAndIncrement());
        }
        byId.put(task.getId(), task);
        return task;
    }

    @Override
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(byId.get(id));
    }

    @Override
    public List<Task> findAll() {
        return List.copyOf(byId.values());
    }

    @Override
    public List<Task> findByDone(boolean done) {
        return byId.values().stream().filter(task -> task.isDone() == done).toList();
    }
}
