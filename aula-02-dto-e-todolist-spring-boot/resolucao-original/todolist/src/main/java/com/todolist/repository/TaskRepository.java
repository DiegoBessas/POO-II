package com.todolist.repository;

import com.todolist.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> { //Task -> Entidade, Long -> Tipo do Id
}

/* Isso automaticamente fornece:

save() → criar / atualizar

findAll() → listar

findById() → buscar por id

deleteById() → deletar

@Repository não é obrigatório, mas ajuda na leitura.
-------------------------------*/
