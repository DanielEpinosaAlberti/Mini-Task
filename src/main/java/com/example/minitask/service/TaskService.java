package com.example.minitask.service;

import com.example.minitask.domain.Task;
import com.example.minitask.domain.exceptions.TaskNotFoundException;
import com.example.minitask.dto.CreateTaskDTO;
import com.example.minitask.dto.TaskResponseDTO;
import com.example.minitask.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public TaskResponseDTO createTask(CreateTaskDTO dto) {
        Task saved = repository.save(new Task(dto.title().strip()));
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public TaskResponseDTO getTask(Long id) {
        return toResponse(repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id)));
    }

    @Transactional(readOnly = true)
    public List<TaskResponseDTO> listTasks(Boolean done) {
        List<Task> tasks = (done == null) ? repository.findAll() : repository.findByDone(done);
        return tasks.stream().map(this::toResponse).toList();
    }

    private TaskResponseDTO toResponse(Task task) {
        return new TaskResponseDTO(task.getId(), task.getTitle(), task.isDone());
    }
}
