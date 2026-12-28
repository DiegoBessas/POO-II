package com.todolist.todolist;

import java.util.List;

import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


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
                    BeanWrapper source = new BeanWrapperImpl(task);
                    BeanWrapper target = new BeanWrapperImpl(existing);

                    for (var property : source.getPropertyDescriptors()) {
                        String propertyName = property.getName();

                        if ("class".equals(propertyName) || "id".equals(propertyName)) {
                            continue;
                        }

                        Object value = source.getPropertyValue(propertyName);
                        if (value != null) {
                            target.setPropertyValue(propertyName, value);
                        }
                    }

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
