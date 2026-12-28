package com.todolist.controller;

import com.todolist.dto.TaskDTO;
import com.todolist.mapper.TaskMapper;
import com.todolist.model.Task;
import com.todolist.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

/*
 * CORREÇÃO (Aula 6 - Implementação de DTO): na versão original, o controller ainda recebia e
 * devolvia a entidade Task. Aqui ele passa a falar apenas com TaskDTO; a conversão
 * DTO <-> entidade é feita pelo TaskMapper (passos 4, 5 e 6 do roteiro).
 */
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
    public ResponseEntity<TaskDTO> create(@Valid @RequestBody TaskDTO dto) {
        Task task = TaskMapper.toEntity(dto);          // DTO -> entidade (o id enviado pelo cliente é ignorado)
        Task savedTask = taskService.save(task);
        return ResponseEntity.ok(TaskMapper.toDTO(savedTask)); // entidade -> DTO
    }

    // READ - listar todas
    @GetMapping
    public ResponseEntity<List<TaskDTO>> listAll() {
        List<TaskDTO> tasks = taskService.findAll()
                .stream()
                .map(TaskMapper::toDTO)
                .toList();
        return ResponseEntity.ok(tasks);
    }

    // READ - buscar por id
    @GetMapping("/{id}")
    public ResponseEntity<TaskDTO> findById(@PathVariable Long id) {
        return taskService.findById(id)
                .map(TaskMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<TaskDTO> update(
            @PathVariable("id") Long id,
            @Valid @RequestBody TaskDTO dto
    ) {
        return taskService.findById(id)
                .map(existing -> {
                    existing.setTitulo(dto.getTitulo());
                    existing.setDescricao(dto.getDescricao());
                    existing.setConcluida(dto.isConcluida());
                    Task updated = taskService.save(existing);
                    return ResponseEntity.ok(TaskMapper.toDTO(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {

        if (!taskService.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        taskService.deleteById(id);
        return ResponseEntity.noContent().build(); // 204
    }
}
