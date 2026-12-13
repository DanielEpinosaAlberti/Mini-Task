package com.example.minitask.service;

import com.example.minitask.domain.Task;
import com.example.minitask.domain.exceptions.TaskNotFoundException;
import com.example.minitask.dto.CreateTaskDTO;
import com.example.minitask.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock TaskRepository repository;
    @InjectMocks TaskService service;

    private Task task(long id, String title, boolean done) {
        Task task = new Task(title);
        task.setId(id);
        task.setDone(done);
        return task;
    }

    @Test
    void createStripsTitleEdges() {
        when(repository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(1L);
            return task;
        });

        var result = service.createTask(new CreateTaskDTO("  Repasar Spring Boot  "));

        assertThat(result.title()).isEqualTo("Repasar Spring Boot");
        assertThat(result.done()).isFalse();
    }

    @Test
    void createPreservesTitleWithoutEdges() {
        when(repository.save(any(Task.class))).thenAnswer(invocation -> {
            Task task = invocation.getArgument(0);
            task.setId(2L);
            return task;
        });

        var result = service.createTask(new CreateTaskDTO("Repasar Spring Boot"));

        assertThat(result.title()).isEqualTo("Repasar Spring Boot");
        assertThat(result.done()).isFalse();
        assertThat(result.id()).isEqualTo(2L);
    }

    @Test
    void getTaskReturnsDto() {
        when(repository.findById(17L)).thenReturn(Optional.of(task(17L, "Comprar pan", false)));

        var result = service.getTask(17L);

        assertThat(result.id()).isEqualTo(17L);
        assertThat(result.title()).isEqualTo("Comprar pan");
    }

    @Test
    void missingTaskHasSpecificException() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getTask(999L))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void listsAndFiltersByDone() {
        Task pending = task(1L, "Pendiente", false);
        Task finished = task(2L, "Terminada", true);
        when(repository.findAll()).thenReturn(List.of(pending, finished));
        when(repository.findByDone(false)).thenReturn(List.of(pending));
        when(repository.findByDone(true)).thenReturn(List.of(finished));

        assertThat(service.listTasks(null)).hasSize(2);
        assertThat(service.listTasks(false)).hasSize(1);
        assertThat(service.listTasks(true).get(0).title()).isEqualTo("Terminada");
    }
}
