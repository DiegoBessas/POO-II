package com.todolist.controller;

import com.todolist.model.Task;
import com.todolist.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;


@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<Task> create(@Valid @RequestBody Task task) {
        Task savedTask = taskService.save(task);
        return ResponseEntity.ok(savedTask);
    }

    // READ - listar todas
    @GetMapping
    public ResponseEntity<List<Task>> listAll() {
        return ResponseEntity.ok(taskService.findAll());
    }

    // READ - buscar por id
    @GetMapping("/{id}")
    public ResponseEntity<Task> findById(@PathVariable Long id) {
        return taskService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<Task> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody Task task
    ) {
        return taskService.findById(id)
                .map(existing -> {
                    existing.setTitulo(task.getTitulo());
                    existing.setDescricao(task.getDescricao());
                    existing.setConcluida(task.isConcluida());
                    return ResponseEntity.ok(taskService.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {

        if (!taskService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        taskService.deleteById(id);
        return ResponseEntity.noContent().build(); // 204
    }
}
