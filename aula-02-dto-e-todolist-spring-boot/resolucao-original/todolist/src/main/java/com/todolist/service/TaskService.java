package com.todolist.service;

import com.todolist.model.Task;
import com.todolist.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service //Marca a classe como um bean de serviço
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) { //injeção por construtor, facilita testes evita @Autowired em campo
        this.taskRepository = taskRepository;
    }

    // CREATE / UPDATE
    public Task save(Task task) {
        return taskRepository.save(task);
    }
    
    public boolean existsById(Long id) {
        return taskRepository.existsById(id);
    }

    // READ - listar todas
    public List<Task> findAll() {
        return taskRepository.findAll();
    }

    // READ - buscar por id
    public Optional<Task> findById(Long id) {
        return taskRepository.findById(id);
    }

    // DELETE
    public void deleteById(Long id) {
        taskRepository.deleteById(id);
    }
}
