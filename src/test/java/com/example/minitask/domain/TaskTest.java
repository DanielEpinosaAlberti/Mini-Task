package com.example.minitask.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TaskTest {

    @Test
    void newTaskShouldNotBeDone() {
        var task = new Task("Comprar leche");

        assertThat(task.isDone()).isFalse();
        assertThat(task.getTitle()).isEqualTo("Comprar leche");
    }
}
